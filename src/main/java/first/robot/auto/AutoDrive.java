package first.robot.auto;

import org.wpilib.command3.Command;
import org.wpilib.driverstation.Alliance;
import org.wpilib.driverstation.MatchState;
import org.wpilib.math.controller.PIDController;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.telemetry.TelemetryTable;

import com.ctre.phoenix6.swerve.SwerveModule.DriveRequestType;
import com.ctre.phoenix6.swerve.SwerveRequest;
import com.ctre.phoenix6.swerve.SwerveRequest.ForwardPerspectiveValue;

import first.robot.Constants;
import first.robot.RobotLog;
import first.robot.subsystems.CommandSwerveDrivetrain;

/**
 * The driving half of an auto: "go to this spot on the field".
 *
 * <p>This is the simplest thing that works: three PID loops (x, y, heading) that push the robot
 * straight at a target pose and stop when it's close. No path files, no planner. It's enough for
 * "score, back up, grab one more, come back", and every piece of it is in this file.
 *
 * <h2>Poses are written for the BLUE alliance</h2>
 * Autos give every pose as if the robot were on blue (origin at blue's right corner, +X toward
 * red, +Y to the left). {@link #forAlliance(Pose2d)} mirrors it when the robot is on red, so one
 * routine works on both sides. TODO (season): check how the 2027 field is mirrored. This assumes
 * it's rotated 180° (like 2022-2026). If it's flipped like a mirror instead, change only that
 * method.
 *
 * <h2>Growing past this</h2>
 * <ul>
 *   <li><b>Curved or timed paths:</b> PathPlanner / Choreo, once they support Commands v3. Their
 *       "follow path" command replaces {@link #driveTo} and nothing else in the autos changes.
 *       (The old {@code SwerveWithPathPlanner-v3} project still has the path files.)</li>
 *   <li><b>Avoiding obstacles:</b> add waypoints: several {@code driveTo} in a row with a loose
 *       tolerance on the ones in the middle.</li>
 *   <li><b>Faster arrival:</b> raise the speed limit and gains below; switch the x/y loops to a
 *       {@code ProfiledPIDController} if it overshoots.</li>
 * </ul>
 */
public class AutoDrive {
    /* TODO: tune on carpet. Start slow; an auto that arrives is worth more than a fast one. */
    private static final double MAX_SPEED_METERS_PER_SECOND = 2.5;
    private static final double MAX_TURN_RADIANS_PER_SECOND = Math.PI;
    /** How close counts as "arrived" */
    private static final double POSITION_TOLERANCE_METERS = 0.05;
    private static final double HEADING_TOLERANCE_RADIANS = Math.toRadians(3);

    private final CommandSwerveDrivetrain drivetrain;

    /* Output is a speed: (meters per second) per meter of error; (radians per second) per radian */
    private final PIDController xController = new PIDController(4.0, 0, 0);
    private final PIDController yController = new PIDController(4.0, 0, 0);
    private final PIDController headingController = new PIDController(5.0, 0, 0);

    /*
     * Field-centric from BLUE's point of view no matter which alliance we're on: auto poses are
     * field coordinates, not "away from the driver".
     */
    private final SwerveRequest.FieldCentric request = new SwerveRequest.FieldCentric()
        .withForwardPerspective(ForwardPerspectiveValue.BlueAlliance)
        .withDriveRequestType(DriveRequestType.Velocity);
    private final SwerveRequest.Idle stop = new SwerveRequest.Idle();

    private final TelemetryTable table = RobotLog.table("Auto");

    public AutoDrive(CommandSwerveDrivetrain drivetrain) {
        this.drivetrain = drivetrain;
        // Heading wraps around: 179° and -179° are 2° apart, not 358°
        headingController.enableContinuousInput(-Math.PI, Math.PI);
    }

    /**
     * Turns a blue-alliance pose into the matching pose for the alliance we're actually on.
     *
     * @param bluePose a pose written for the blue alliance
     */
    public static Pose2d forAlliance(Pose2d bluePose) {
        final boolean isRed = MatchState.getAlliance().orElse(Alliance.BLUE) == Alliance.RED;
        if (!isRed) {
            return bluePose;
        }
        return new Pose2d(
            Constants.Field.LENGTH_METERS - bluePose.getX(),
            Constants.Field.WIDTH_METERS - bluePose.getY(),
            bluePose.getRotation().plus(Rotation2d.k180deg)
        );
    }

    /**
     * Tells the drivetrain "you are here". The first step of every auto: the robot can't know
     * where it was placed until it sees an AprilTag, and it may not see one before it moves.
     *
     * @param bluePose where the robot was placed, written for the blue alliance
     */
    public Command resetPose(Pose2d bluePose) {
        return Command.noRequirements(coroutine -> {
            final Pose2d pose = forAlliance(bluePose);
            drivetrain.resetPose(pose);
            RobotLog.event("Auto: pose reset to " + pose);
        }).named("AutoDrive.ResetPose");
    }

    /**
     * Drives straight to a pose and ends when the robot is there.
     *
     * <p>Wrap it in a timeout wherever something could be in the way:
     * {@code drive.driveTo("ToPiece", pose).withTimeout(Seconds.of(4))}.
     *
     * @param name     shows up in the log as "AutoDrive.name"
     * @param bluePose where to go, written for the blue alliance
     */
    public Command driveTo(String name, Pose2d bluePose) {
        return drivetrain.run(coroutine -> {
            // Worked out when the command STARTS, not when the auto is built: the alliance isn't
            // known until the Driver Station connects.
            final Pose2d target = forAlliance(bluePose);
            xController.reset();
            yController.reset();
            headingController.reset();
            RobotLog.event("Auto: driving to " + name);

            while (true) {
                final Pose2d pose = drivetrain.getState().Pose;
                final double distance = pose.getTranslation().getDistance(target.getTranslation());
                final double headingError = Math.abs(target.getRotation().minus(pose.getRotation()).getRadians());

                /* LOGGING: where the auto is trying to go, to compare with Drive/Pose */
                table.log("Target Pose", target, Pose2d.struct);
                table.log("Distance To Target (m)", distance);

                if (distance < POSITION_TOLERANCE_METERS && headingError < HEADING_TOLERANCE_RADIANS) {
                    break;
                }

                drivetrain.setControl(request
                    .withVelocityX(limit(xController.calculate(pose.getX(), target.getX()), MAX_SPEED_METERS_PER_SECOND))
                    .withVelocityY(limit(yController.calculate(pose.getY(), target.getY()), MAX_SPEED_METERS_PER_SECOND))
                    .withRotationalRate(limit(
                        headingController.calculate(pose.getRotation().getRadians(), target.getRotation().getRadians()),
                        MAX_TURN_RADIANS_PER_SECOND)));

                coroutine.yield();      // wait for the next loop, then go around again
            }

            drivetrain.setControl(stop);
            RobotLog.event("Auto: arrived at " + name);
        }).named("AutoDrive." + name);
    }

    private static double limit(double value, double max) {
        return Math.max(-max, Math.min(max, value));
    }
}
