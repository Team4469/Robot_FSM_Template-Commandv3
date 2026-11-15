package first.robot.opmodes.auto;

import static org.wpilib.units.Units.*;

import org.wpilib.command3.Command;
import org.wpilib.command3.button.RobotModeTriggers;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.opmode.Autonomous;
import org.wpilib.opmode.OpMode;

import first.robot.Robot;
import first.robot.RobotLog;
import first.robot.auto.AutoDrive;
import first.robot.superstructure.Superstructure;

/**
 * TEMPLATE auto: score the preload, drive to a game piece and pick it up, drive back, score it.
 *
 * <h2>How an auto is built</h2>
 * An auto is two commands running side by side for the whole autonomous period:
 * <ol>
 *   <li><b>The superstructure's state machine</b>, exactly as in teleop.</li>
 *   <li><b>The routine</b>: a list of steps, read top to bottom, that plays the part of the
 *       driver: it drives the robot ({@link AutoDrive}) and makes the same requests the driver's
 *       buttons make ({@code intakeUntilHolding}, {@code scoreUntilDone}).</li>
 * </ol>
 * Because the routine only makes requests, an auto can't do anything to a mechanism that teleop
 * couldn't, and everything learned tuning one carries to the other.
 *
 * <h2>Writing the routine</h2>
 * Inside the routine, {@code coroutine.await(command)} means "run this and wait until it's done",
 * and {@code coroutine.awaitAll(a, b)} means "run these together and wait for both". It's
 * ordinary Java in between, so {@code if}, loops and variables all work:
 * <pre>
 *   if (!superstructure.hasGamePiece()) { ...go for a different piece... }
 * </pre>
 * Give every step that waits on the real world a timeout. A missed game piece should cost a
 * second, not the rest of the auto.
 *
 * <h2>Making a new auto</h2>
 * Copy this file, rename the class, change the {@code @Autonomous} name (that's what the Driver
 * Station lists), and change the poses and steps. No other file needs to know about it.
 * Try it in the simulator first: see the README.
 */
@Autonomous(name = "Example: Score, Fetch, Score")
public class ExampleAuto implements OpMode {
    /*
     * Where things are, written for the BLUE alliance (AutoDrive mirrors them on red).
     * TODO (season): real poses. Get them by driving the robot there and reading "Drive/Pose",
     * or from the field drawings.
     */
    private static final Pose2d START = new Pose2d(2.0, 4.0, Rotation2d.ZERO);
    private static final Pose2d GAME_PIECE = new Pose2d(4.0, 4.5, Rotation2d.ZERO);

    public ExampleAuto(Robot robot) {
        final AutoDrive drive = robot.autoDrive;
        final Superstructure superstructure = robot.superstructure;

        final Command routine = Command.noRequirements(coroutine -> {
            // 1. Tell the drivetrain where the robot was placed
            coroutine.await(drive.resetPose(START));

            // 2. Score the preload
            RobotLog.event("Auto: step 2, score the preload");
            coroutine.await(superstructure.scoreUntilDone().withTimeout(Seconds.of(3)));

            // 3. Drive to the game piece with the intake running, until we arrive AND have it
            RobotLog.event("Auto: step 3, fetch a game piece");
            coroutine.awaitAll(
                drive.driveTo("ToGamePiece", GAME_PIECE).withTimeout(Seconds.of(4)),
                superstructure.intakeUntilHolding().withTimeout(Seconds.of(5))
            );

            // 4. Drive back
            RobotLog.event("Auto: step 4, drive back");
            coroutine.await(drive.driveTo("ToScore", START).withTimeout(Seconds.of(4)));

            // 5. Score it (scoreUntilDone skips itself if step 3 came back empty-handed)
            RobotLog.event("Auto: step 5, score");
            coroutine.await(superstructure.scoreUntilDone().withTimeout(Seconds.of(3)));

            RobotLog.event("Auto: finished");
        }).named("ExampleAuto");

        // Both run for as long as autonomous is enabled, and stop when it ends
        RobotModeTriggers.autonomous().whileTrue(superstructure.createStateMachine());
        RobotModeTriggers.autonomous().whileTrue(routine);

        /*
         * Autos drive on wheels and gyro alone, as in 2026: one bad camera estimate mid-routine
         * moves every pose after it. Vision comes back by itself when the auto ends.
         * TODO (season): delete this line if the autos need the cameras (long routines where the
         * wheels drift, or aiming at a tag).
         */
        RobotModeTriggers.autonomous().whileTrue(robot.vision.ignore());
    }
}
