// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

import static org.wpilib.units.Units.*;

import org.wpilib.command3.Scheduler;
import org.wpilib.command3.button.CommandXboxController;
import org.wpilib.command3.button.RobotModeTriggers;
import org.wpilib.framework.OpModeRobot;

import com.ctre.phoenix6.swerve.SwerveRequest;

import first.robot.auto.AutoDrive;
import first.robot.generated.TunerConstants;
import first.robot.simulation.SuperstructureSim;
import first.robot.subsystems.CommandSwerveDrivetrain;
import first.robot.subsystems.Vision;
import first.robot.superstructure.Superstructure;

/**
 * The robot: the hardware and helpers that every opmode shares. Start reading the project here.
 *
 * <h2>Map of the project</h2>
 * <pre>
 *   Robot.java              (this file) builds everything once, runs the scheduler every loop
 *   Constants.java          CAN IDs, ports, camera names: the wiring sheet
 *   RobotLog.java           logging: starts the log files, logs robot-wide numbers
 *   SwerveTelemetry.java    logging for the drivetrain
 *
 *   generated/              TunerConstants.java, written by Tuner X. Regenerate, don't edit.
 *   subsystems/             one file per mechanism: its motor, its readings, its commands
 *       CommandSwerveDrivetrain   the swerve drive (CTRE)
 *       Mechanism1                TEMPLATE: goes to positions (arm, elevator, wrist)
 *       Mechanism2                TEMPLATE: spins (intake, rollers), with a game piece sensor
 *       Vision                    the Limelights
 *   superstructure/         Superstructure.java: the state machine that runs the mechanisms together
 *   auto/                   AutoDrive.java: "drive to this pose", for autos
 *   simulation/             pretend physics, only used on a laptop
 *   util/                   Requests.java: the "ask, don't do" command that buttons and autos use
 *   opmodes/                what shows up in the Driver Station's opmode list
 *       teleop/DriveTeleop        the driver's controls
 *       auto/...                  one file per autonomous routine
 *       utility/SysIdUtility      drivetrain characterization
 * </pre>
 *
 * <h2>Who is allowed to do what</h2>
 * <pre>
 *   opmodes  ──ask──▶  Superstructure (requests)  ──commands──▶  mechanisms  ──▶  motors
 *   opmodes  ──commands──▶  drivetrain
 * </pre>
 * Opmodes never touch a motor, and mechanisms never look at a controller. Keeping to that is
 * what lets teleop, auto and the simulator all run the exact same mechanism code.
 *
 * <h2>Opmodes</h2>
 * Every class in {@code first.robot.opmodes} marked {@code @Teleop}, {@code @Autonomous} or
 * {@code @Utility} is found automatically and listed on the Driver Station. One is created when
 * it's picked, and the buttons and commands it sets up only work while it's picked. Anything set
 * up here, in the Robot constructor, applies all the time.
 */
public class Robot extends OpModeRobot {
    /** Top driving speed, in meters per second */
    public final double maxSpeed = TunerConstants.kSpeedAt12Volts.in(MetersPerSecond);
    /** Top turning speed (3/4 of a rotation per second), in radians per second */
    public final double maxAngularRate = RotationsPerSecond.of(0.75).in(RadiansPerSecond);

    /* ---- Controllers. RAIDSystems reads these lines: keep "new CommandXboxController(port)". ---- */
    public final CommandXboxController controller = new CommandXboxController(Constants.Controllers.DRIVER_PORT);

    /* ---- Hardware ---- */
    public final CommandSwerveDrivetrain drivetrain = TunerConstants.createDrivetrain();
    /** Every mechanism except the drivetrain, run by a state machine */
    public final Superstructure superstructure = new Superstructure();
    /** The Limelights. Feeds the drivetrain's position estimate on its own; opmodes can only switch it off. */
    public final Vision vision = new Vision(drivetrain);

    /* ---- Helpers for opmodes ---- */
    public final AutoDrive autoDrive = new AutoDrive(drivetrain);

    private final Scheduler scheduler = Scheduler.getDefault();

    public Robot() {
        /*
         * LOGGING: start the log files. (The fields above are created before this line runs, and
         * that's fine: devices report their own startup problems to the Driver Station, and
         * Phoenix logs them in the hoot file.)
         */
        RobotLog.start();

        /* LOGGING: the drivetrain hands its state to SwerveTelemetry every odometry update */
        final var swerveTelemetry = new SwerveTelemetry(drivetrain.getKinematics());
        drivetrain.registerTelemetry(swerveTelemetry::telemeterize);

        // While disabled, let the drive motors go to their neutral mode, whichever opmode is picked
        final var idle = new SwerveRequest.Idle();
        RobotModeTriggers.disabled().whileTrue(
            drivetrain.applyRequest("Drivetrain.DisabledIdle", () -> idle)
        );

        /*
         * SIMULATION: on a laptop, put pretend physics behind the mechanisms' motors. The
         * drivetrain simulates itself (see CommandSwerveDrivetrain.startSimThread). Nothing else
         * in the project checks isSimulation(): the rest of the code can't tell the difference.
         */
        if (isSimulation()) {
            final var sim = new SuperstructureSim(superstructure);
            sim.preload();      // start with a game piece, like a match. Remove to start empty.
        }
    }

    @Override
    public void robotPeriodic() {
        final long loopStart = System.nanoTime();

        /*
         * Runs everything: reads the buttons, runs each scheduled command for one step, and
         * calls every periodic that a mechanism registered (which is where their logging is).
         */
        scheduler.run();

        /* LOGGING: robot-wide numbers, last, so the loop time covers the whole loop's work */
        RobotLog.periodic((System.nanoTime() - loopStart) / 1e6);      // nanoseconds -> milliseconds
    }
}
