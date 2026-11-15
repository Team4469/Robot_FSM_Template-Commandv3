package first.robot.subsystems;

import static org.wpilib.units.Units.*;

import org.wpilib.command3.Command;
import org.wpilib.command3.Scheduler;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.util.Units;
import org.wpilib.telemetry.TelemetryTable;
import org.wpilib.util.Alert;

import com.limelightvision.IMUMode;
import com.limelightvision.Limelight;
import com.limelightvision.PoseEstimate;
import com.limelightvision.PoseEstimateConfig;
import com.limelightvision.PoseEstimateType;

import first.robot.Constants;
import first.robot.RobotLog;
import first.robot.util.Requests;

/**
 * The Limelights. Every camera frame that shows AprilTags is an offer: "I think the robot is
 * HERE". This class decides which offers to believe, and hands those to the CTRE drivetrain,
 * which blends them with the wheels and the gyro into one position ("Drive/Pose").
 *
 * <pre>
 *   drivetrain heading ──▶ every Limelight           (MegaTag2 needs to know which way we face)
 *
 *   each camera frame ──▶ FILTERS: believable? ──no──▶ logged with the reason, then dropped
 *                              │ yes
 *                              ▼
 *                         TRUST: how much?  ──▶ drivetrain.addVisionMeasurement(pose, time, trust)
 * </pre>
 *
 * <p>These are the 2026 robot's rules, carried over. In 2026 they were written out by hand
 * inside DriveSubsystem; LimelightLib 2 now has the same checks built in, so here each rule is
 * one line of configuration ({@link #filters}) and the library does the checking.
 *
 * <p>This isn't a {@code Mechanism}: it has no motors, so nothing ever needs to "require" it.
 *
 * <h2>The two ways a Limelight works out a pose</h2>
 * <ul>
 *   <li><b>MegaTag 1</b>: from the tags alone. Needs no help from the robot, and can find the
 *       heading as well as the position, but one far-away tag can fool it. The 2026 default.</li>
 *   <li><b>MegaTag 2</b>: from the tags plus our gyro heading. Steadier, but only as good as the
 *       gyro, and wrong while the robot spins fast.</li>
 * </ul>
 * Pick one with {@link #MODE}. Either way the cameras' heading is never used: the gyro is better.
 *
 * <h2>Before the cameras work on the robot</h2>
 * <ol>
 *   <li>Give each camera its name on its web page, and list it with its mounting position in
 *       {@code Constants.Vision.CAMERAS}.</li>
 *   <li>Upload the season's AprilTag field map to each camera.</li>
 *   <li>Drive around with tags in view and compare "Vision/&lt;camera&gt;/Pose" with "Drive/Pose"
 *       in AdvantageScope. They should sit on top of each other. If one camera is off, its
 *       mounting numbers are wrong.</li>
 * </ol>
 *
 * <h2>Logging</h2>
 * Each camera's raw data is in the .wpilog already: it lives in NetworkTables under the camera's
 * name ("/limelight-front/..."), RobotLog logs all of NetworkTables, and RAIDLogs' vision checks
 * read it from there. What's logged below is what WE decided: used or not, and why not.
 */
public class Vision {

    /* ------------------------------------------------------------------------------------ */
    /* Settings (the 2026 values; TODO: retune on the new robot)                             */
    /* ------------------------------------------------------------------------------------ */

    /** Which pose the cameras are asked for. See the class comment. */
    public enum Mode {
        MEGATAG_1(PoseEstimateType.MT1_WPIBLUE),
        MEGATAG_2(PoseEstimateType.MT2_WPIBLUE);

        private final PoseEstimateType type;

        Mode(PoseEstimateType type) {
            this.type = type;
        }
    }

    private static final Mode MODE = Mode.MEGATAG_1;

    /** MegaTag 2 only: ignore the cameras while the robot spins faster than this */
    private static final double MAX_TURN_RATE_ROTATIONS_PER_SECOND = 1.0;

    /**
     * FILTERS and TRUST, shared by both modes. An estimate that fails any filter is dropped.
     *
     * <p>Trust is a "standard deviation" in meters: roughly how far off we expect the estimate to
     * be. Bigger = believe it less. It grows with distance and shrinks with more tags in view:
     * <pre>
     *   trust = 0.7 × distance^1.2 ÷ tags      but never below 0.3 m or above 6 m
     *
     *   1 tag  at 2 m ─▶ 1.6 m (a nudge)       2 tags at 2 m ─▶ 0.8 m
     *   1 tag  at 4 m ─▶ 3.7 m (barely)        2 tags at 4 m ─▶ 1.8 m
     * </pre>
     */
    private static PoseEstimateConfig filters() {
        return new PoseEstimateConfig()
            /* Believable? */
            .withMinAvgTagArea(0.08)            // tags smaller than this (% of the image) are too far to read well
            .withMaxAvgTagDistance(5.0)         // meters
            .withFieldBounds(Constants.Field.LENGTH_METERS, Constants.Field.WIDTH_METERS)
            .withFieldBoundsMargin(0.5)         // the robot can't be more than this far outside the field
            /* How much? */
            .withStdDevXY(0.7, 0.3, 6.0)        // base, smallest, largest (meters)
            .withStdDevDistanceScaling(1.2)     // distance^1.2
            .withStdDevTagCountDivision(1.0)    // ÷ tags
            .withStdDevTheta(PoseEstimateConfig.UNTRUSTED);     // never take heading from a camera
    }

    /** MegaTag 1 adds: a lone tag must be unambiguous (it can look the same from two places) */
    private static final PoseEstimateConfig MEGATAG_1_FILTERS = filters().withMaxSingleTagAmbiguity(0.2);

    /** MegaTag 2 adds: at least two tags */
    private static final PoseEstimateConfig MEGATAG_2_FILTERS = filters().withMinTagCount(2);

    /* ------------------------------------------------------------------------------------ */
    /* The cameras                                                                           */
    /* ------------------------------------------------------------------------------------ */

    /** One camera, with the things that go with it */
    private record Camera(String name, Limelight limelight, TelemetryTable table) {}

    private final Camera[] cameras;
    private final CommandSwerveDrivetrain drivetrain;
    private final TelemetryTable table = RobotLog.table("Vision");

    /** Shows on the dashboard (and in the log) while any camera isn't answering, and names which */
    private final Alert disconnectedAlert = new Alert("Vision", "Limelight not connected", Alert.Level.MEDIUM);

    /** False while something has asked us not to believe the cameras (see {@link #ignore()}) */
    private boolean trusted = true;

    public Vision(CommandSwerveDrivetrain drivetrain) {
        this.drivetrain = drivetrain;

        final var configs = Constants.Vision.CAMERAS;
        cameras = new Camera[configs.length];
        for (int i = 0; i < configs.length; i++) {
            final var config = configs[i];

            final var limelight = new Limelight(
                config.name(),
                config.forward().in(Meters), config.left().in(Meters), config.up().in(Meters),
                config.roll().in(Degrees), config.pitch().in(Degrees), config.yaw().in(Degrees)
            )
                .withPoseEstimateConfig_MT1(MEGATAG_1_FILTERS)
                .withPoseEstimateConfig_MT2(MEGATAG_2_FILTERS);

            /*
             * A Limelight 4 has its own gyro. In this mode it uses that gyro between frames and
             * keeps correcting it from what MegaTag 1 sees, so it stays right without us.
             * (Ignored by cameras without a gyro.)
             */
            limelight.setIMUMode(IMUMode.INTERNAL_MT1_ASSIST);
            limelight.setIMUAssistAlpha(0.005);

            if (Constants.Vision.TAG_IDS.length > 0) {
                limelight.setFiducialIDFiltersOverride(Constants.Vision.TAG_IDS);
            }

            cameras[i] = new Camera(config.name(), limelight, table.getTable(config.name()));
        }

        Scheduler.getDefault().addPeriodic(this::periodic);
    }

    /* ------------------------------------------------------------------------------------ */
    /* Turning vision off                                                                    */
    /* ------------------------------------------------------------------------------------ */

    /**
     * Stops believing the cameras for as long as this command runs, and starts again when it
     * ends. The robot then knows where it is from the wheels and gyro alone.
     *
     * <p>Two uses, both from 2026: an operator switch for when a camera is clearly wrong in a
     * match ("Fail Limelight"), and autos, where a bad estimate mid-path is worse than a little
     * wheel drift. The cameras keep running and keep being logged, so the log still shows what
     * vision <i>would</i> have said.
     */
    public Command ignore() {
        return Requests.hold("Vision.Ignore", ignoring -> trusted = !ignoring);
    }

    /** @return true when the cameras' estimates are being used */
    public boolean isTrusted() {
        return trusted;
    }

    /* ------------------------------------------------------------------------------------ */
    /* Every loop                                                                            */
    /* ------------------------------------------------------------------------------------ */

    private void periodic() {
        final var driveState = drivetrain.getState();
        final double turnRate = Units.radiansToRotations(driveState.Velocity.omega);

        // One call tells every camera which way the robot faces (and how fast it's turning)
        Limelight.setSharedRobotOrientation(
            driveState.Pose.getRotation().getDegrees(), Units.rotationsToDegrees(turnRate), 0, 0, 0, 0);

        final boolean turningTooFast =
            MODE == Mode.MEGATAG_2 && Math.abs(turnRate) > MAX_TURN_RATE_ROTATIONS_PER_SECOND;

        String disconnected = "";
        for (final Camera camera : cameras) {
            final boolean connected = camera.limelight().isConnected();
            if (!connected) {
                disconnected += " " + camera.name();
            }

            /*
             * Cameras can send several frames per robot loop, so take every frame that arrived
             * since last time, not just the newest: each one that passes makes the pose better.
             */
            int used = 0;
            String rejection = connected ? "no new frame" : "not connected";
            Pose2d lastPose = null;

            for (final PoseEstimate estimate : camera.limelight().readPoseEstimateQueue(MODE.type)) {
                rejection = reasonToReject(estimate, turningTooFast);
                lastPose = estimate.pose;
                if (rejection.isEmpty()) {
                    // estimate.stdDevs is the TRUST worked out by filters() for this frame
                    drivetrain.addVisionMeasurement(estimate.pose, estimate.timestampSeconds, estimate.stdDevs);
                    used++;
                }
                camera.table().log("Tag Count", estimate.fieldedTagCount);
                camera.table().log("Avg Tag Distance (m)", estimate.avgTagDistanceMeters);
                camera.table().log("Trust (m)", estimate.stdDevs.get(0));
            }

            /* LOGGING: what we decided about this camera this loop */
            camera.table().log("Connected", connected);
            camera.table().log("Used", used > 0);
            camera.table().log("Rejection", rejection);        // of the newest frame; "" = used
            if (lastPose != null) {
                // Only when there is one: a made-up (0, 0) would look like a pose jump in the log
                camera.table().log("Pose", lastPose, Pose2d.struct);
            }
        }

        disconnectedAlert.setText("Limelight not connected:" + disconnected);
        disconnectedAlert.set(!disconnected.isEmpty());

        table.log("Mode", MODE.name());
        table.log("Trusted", trusted);
    }

    /**
     * Why this estimate shouldn't be used, in words for the log, or "" if it should be.
     *
     * <p>When the robot mis-aims in a match, this is how to tell "vision was wrong" from "vision
     * was ignored".
     */
    private String reasonToReject(PoseEstimate estimate, boolean turningTooFast) {
        if (!estimate.isValid()) {
            // The library's filters said no: "TAG_AREA", "TAG_DISTANCE|FIELD_BOUNDS", ...
            final String flags = PoseEstimateConfig.describeRejection(estimate.rejectionFlags);
            return flags.isEmpty() ? "no tags" : flags;
        }
        if (turningTooFast) {
            return "turning too fast";
        }
        if (!trusted) {
            return "vision ignored";
        }
        /*
         * TODO (season): rules about THIS year's field go here, as more "if ... return" lines.
         * 2026's was: ignore vision while crossing the bump, where the robot tilts and the
         * cameras see the tags from the wrong angle:
         *     if (Field.inBumpZone(drivetrain.getState().Pose)) return "on the bump";
         */
        return "";
    }
}
