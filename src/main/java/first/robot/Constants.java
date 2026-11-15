package first.robot;

import static org.wpilib.units.Units.*;

import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.Distance;

import com.ctre.phoenix6.CANBus;

/**
 * The robot's "wiring sheet": every CAN ID, port and network name, in one file.
 *
 * <h2>What goes here, and what doesn't</h2>
 * <ul>
 *   <li><b>Here:</b> anything you'd need to know to wire or re-wire the robot: CAN IDs, CAN bus
 *       names, DIO ports, controller ports, Limelight names.</li>
 *   <li><b>Not here:</b> tuning (gains, gear ratios, setpoints, speeds). Those live in the
 *       mechanism's own file, next to the code that uses them, so a mechanism can be read top to
 *       bottom without jumping between files.</li>
 *   <li><b>Not here either:</b> the swerve drive's IDs. Tuner X generates those into
 *       {@code generated/TunerConstants.java}; don't copy them.</li>
 * </ul>
 *
 * <h2>RAIDSystems reads this file</h2>
 * RAIDSystems' "Sync code" finds every {@code new TalonFX(ID, BUS)} (and CANcoder, CANrange, ...)
 * in the project and follows the ID and bus back to the constants here. Keep it readable for the
 * parser:
 * <ul>
 *   <li>Each ID is a plain {@code public static final int NAME = number;} (no math, no lookups).</li>
 *   <li>Each bus is a {@code public static final CANBus NAME = new CANBus("name");}.</li>
 *   <li>Create each device in the mechanism class that owns it: RAIDSystems (and RAIDLogs, which
 *       copies it) groups devices into mechanisms by the class they're created in.</li>
 * </ul>
 * To check what RAIDSystems will see, without pushing: in the RAIDSystems project run
 * {@code bun scripts/parse-local.ts <this project's folder>}.
 */
public final class Constants {
    private Constants() {}

    /** Driver station USB ports (the order of the controllers on the Driver Station's USB tab) */
    public static final class Controllers {
        private Controllers() {}

        public static final int DRIVER_PORT = 0;
        // public static final int OPERATOR_PORT = 1;   // TODO: add when there's a second controller
    }

    /** CAN buses and IDs. An ID must be unique among devices of the same type on the same bus. */
    public static final class CAN {
        private CAN() {}

        /**
         * The bus the mechanisms are on. {@code new CANBus()} is the controller's built-in bus
         * (RAIDSystems calls it "rio"). For a CANivore, name it: {@code new CANBus("canivore")}.
         * The swerve drive's bus is separate: {@code TunerConstants.kCANBus}.
         *
         * <p>Phoenix Pro: devices on a CANivore (CAN FD) can time-sync their signals. If the
         * mechanisms move to the CANivore, this is the only line to change.
         */
        public static final CANBus MECHANISM_BUS = new CANBus();

        /* IDs 0-19 are left for the swerve drive (see TunerConstants). Mechanisms start at 20. */

        /** TODO: rename with the mechanism (for example ARM_MOTOR) */
        public static final int MECHANISM_1_MOTOR = 20;
        /** TODO: rename with the mechanism (for example INTAKE_MOTOR) */
        public static final int MECHANISM_2_MOTOR = 21;
    }

    /** Digital input / output ports on the controller */
    public static final class DIO {
        private DIO() {}

        /** Beam break that sees a game piece inside Mechanism 2 */
        public static final int MECHANISM_2_BEAM_BREAK = 0;
    }

    /**
     * The Limelights: what each one is called and where it's bolted on.
     *
     * <p>Mounting numbers are measured from the center of the robot at floor height, the same six
     * boxes as the camera's web page (Settings › Camera Pose in Robot Space). Setting them here
     * overrides the web page, so a swapped-in spare camera is right as soon as it has its name.
     */
    public static final class Vision {
        private Vision() {}

        /**
         * One Limelight.
         *
         * @param name    the camera's hostname (its web page, Settings › Hostname). RAIDLogs finds
         *                Limelights in the log by this name, so it must start with "limelight"
         * @param forward how far the lens is toward the front of the robot (negative = toward the back)
         * @param left    how far toward the robot's left (negative = right)
         * @param up      how far above the floor
         * @param roll    tilt sideways, almost always 0
         * @param pitch   tilt up from level (positive = looking up)
         * @param yaw     which way it faces: 0 = forward, 90 = left, 180 = backward
         */
        public record Camera(
            String name, Distance forward, Distance left, Distance up, Angle roll, Angle pitch, Angle yaw
        ) {}

        /**
         * Every camera on the robot. Add or remove lines here; nothing else changes.
         * TODO: names and mounting for the new robot (these are the 2026 robot's two cameras).
         */
        public static final Camera[] CAMERAS = {
            new Camera("limelight-front",
                Inches.of(0.545), Inches.of(0), Inches.of(21.729),
                Degrees.of(0), Degrees.of(33), Degrees.of(0)),
            new Camera("limelight-rear",
                Inches.of(-11.6), Inches.of(0), Inches.of(6.6875),
                Degrees.of(0), Degrees.of(30), Degrees.of(180)),
        };

        /**
         * The only AprilTags the cameras may use to work out where the robot is. Empty = all of
         * them. Use it to leave out tags that are unreliable for the season's field (in 2026, the
         * ones on the sides of the hubs).
         * TODO (season): fill in once the field's tag layout is known.
         */
        public static final int[] TAG_IDS = {};
    }

    /**
     * The field, for autos. TODO: replace with the 2027 field once the game is released (these are
     * the 2026 numbers).
     */
    public static final class Field {
        private Field() {}

        public static final double LENGTH_METERS = 16.54;
        public static final double WIDTH_METERS = 8.07;
    }
}
