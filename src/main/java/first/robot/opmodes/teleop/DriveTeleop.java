package first.robot.opmodes.teleop;

import org.wpilib.command3.button.CommandXboxController;
import org.wpilib.command3.button.RobotModeTriggers;
import org.wpilib.opmode.OpMode;
import org.wpilib.opmode.Teleop;

import com.ctre.phoenix6.swerve.SwerveModule.DriveRequestType;
import com.ctre.phoenix6.swerve.SwerveRequest;

import first.robot.Robot;
import first.robot.subsystems.CommandSwerveDrivetrain;
import first.robot.superstructure.Superstructure;

/**
 * The driver's controls: one Xbox controller (port 0).
 *
 * <pre>
 *   Left stick ............ drive (field-centric)
 *   Right stick (X) ....... turn
 *   Left bumper ........... reset which way is "forward"
 *
 *   Right trigger (hold) .. intake a game piece
 *   Right bumper (hold) ... score (starts once the robot is in position)
 *
 *   View (back) button .... stop trusting the Limelights / trust them again
 * </pre>
 *
 * <h2>Rules for this file</h2>
 * <ul>
 *   <li>Buttons only make <b>requests</b> ({@code superstructure.requestIntake()}). They never
 *       run a mechanism directly; the state machine decides what the robot does about it.</li>
 *   <li>One binding per line, with a plain-words comment right above it. RAIDSystems shows that
 *       comment as the button's description on its Controls page, for the drive team to
 *       approve. Write it for a driver, not a programmer.</li>
 *   <li>Keep the table above in step with the bindings below.</li>
 * </ul>
 */
@Teleop(name = "Drive")
public class DriveTeleop implements OpMode {
    private final SwerveRequest.FieldCentric drive = new SwerveRequest.FieldCentric()
        .withDriveRequestType(DriveRequestType.OpenLoopVoltage);

    public DriveTeleop(Robot robot) {
        final CommandSwerveDrivetrain drivetrain = robot.drivetrain;
        final CommandXboxController controller = robot.controller;
        final Superstructure superstructure = robot.superstructure;

        /* ---- Driving ---- */

        // Drive with the left stick, turn with the right stick
        // (X is forward and Y is left in WPILib, so the sticks are negated)
        drivetrain.setDefaultCommand(
            drivetrain.applyRequest("Drivetrain.FieldCentricDrive", () ->
                drive.withVelocityX(-controller.getLeftY() * robot.maxSpeed)
                    .withVelocityY(-controller.getLeftX() * robot.maxSpeed)
                    .withRotationalRate(-controller.getRightX() * robot.maxAngularRate)
            )
        );

        // Make the way the robot is facing now "forward"
        controller.leftBumper().onTrue(drivetrain.seedFieldCentricCommand());

        /* ---- Superstructure ---- */

        // The state machine runs the whole time teleop is enabled, and starts from IDLE
        RobotModeTriggers.teleop().whileTrue(superstructure.createStateMachine());

        // Hold to pick up a game piece
        controller.rightTrigger().whileTrue(superstructure.requestIntake());

        // Hold to score; the robot scores as soon as it's in position
        controller.rightBumper().whileTrue(superstructure.requestScore());

        /* ---- Vision ---- */

        // Press to stop trusting the Limelights; press again to trust them
        controller.view().toggleOnTrue(robot.vision.ignore());

        /*
         * TODO (season): more buttons go here, each one a request on the superstructure.
         *
         * A second controller: add it to Robot.java (and its port to Constants), then bind its
         * buttons here the same way.
         */
    }
}
