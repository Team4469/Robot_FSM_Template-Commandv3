package first.robot;

import org.wpilib.datalog.BooleanLogEntry;
import org.wpilib.driverstation.DriverStation;
import org.wpilib.driverstation.MatchState;
import org.wpilib.driverstation.RobotState;
import org.wpilib.system.DataLogManager;
import org.wpilib.system.RobotController;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.telemetry.TelemetryTable;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.SignalLogger;

/**
 * Everything about logging, in one place. Robot.java calls {@link #start()} once and
 * {@link #periodic(double)} every loop; the rest of the code logs through {@link #table(String)}
 * and {@link #event(String)}.
 *
 * <h2>The two log files the robot writes</h2>
 * <pre>
 *   .wpilog  (WPILib)   Everything published to NetworkTables, plus the Driver Station state.
 *                       This is where OUR numbers go: states, targets, poses, Limelights.
 *                       Started here, by DataLogManager.
 *
 *   .hoot    (CTRE)     Every signal of every CTRE device (position, current, temperature,
 *                       faults, ...) at full rate, one file per CAN bus. Phoenix writes it by
 *                       itself; we never log motor signals by hand.
 *                       Convert for RAIDLogs with:  bun run hoots &lt;folder&gt;   (uses CTRE's owlet)
 * </pre>
 * After a match, the pit crew uploads both (and the Driver Station's .dslog) to RAIDLogs.
 *
 * <h2>How to log something</h2>
 * <pre>
 *   private final TelemetryTable table = RobotLog.table("Mechanism1");   // once, as a field
 *   table.log("Position (deg)", angle.in(Degrees));                      // every loop
 *   RobotLog.event("Mechanism1 hit its soft limit");                     // when something happens
 * </pre>
 * {@code table.log} shows the value live (NetworkTables › Telemetry › Mechanism1 in the simulator,
 * Elastic or AdvantageScope) <i>and</i> saves it in the .wpilog. There's nothing else to do.
 *
 * <h2>Names RAIDLogs looks for</h2>
 * RAIDLogs finds these entries by how their names END, so keep the endings exactly as written.
 * (If a name must change, a programmer can map it by hand in RAIDLogs › Event setup › Signals.)
 * <pre>
 *   Logged in this file:
 *     DS:enabled, DS:autonomous                    when the robot was enabled, and in which mode
 *     SystemStats/BatteryVoltage                   battery checks
 *     SystemStats/BrownedOut                       brownout check
 *     SystemStats/CANBus/Utilization               CAN checks (0 to 1)
 *     SystemStats/CANBus/OffCount
 *     SystemStats/CANBus/ReceiveErrorCount
 *     SystemStats/CANBus/TransmitErrorCount
 *     Robot/LoopTimeMs                             loop overrun check
 *
 *   Logged where the value is made:
 *     Superstructure/State                         what the robot was doing (Superstructure.java)
 *     Drive/Pose                                   where the robot thought it was (SwerveTelemetry.java)
 *     Drive/MeasuredSpeeds, Drive/CommandedSpeeds  (SwerveTelemetry.java)
 *     /limelight.../...                            each Limelight's own NetworkTables table, logged
 *                                                  automatically because we log NetworkTables
 * </pre>
 *
 * <h2>Rules of thumb</h2>
 * <ul>
 *   <li>Log what the code <b>decided</b> (state, target, "at target", "has game piece"). The hoot
 *       file already has what the motors <b>did</b>.</li>
 *   <li>Put the unit in the name: "Position (deg)", "Height (m)".</li>
 *   <li>One table per mechanism, named like its class. RAIDSystems names mechanisms the same way,
 *       so the log, the schematic and the code all use one name.</li>
 *   <li>Don't build strings every loop ({@code "x=" + x}). Log the number.</li>
 * </ul>
 */
public final class RobotLog {
    private RobotLog() {}

    private static final TelemetryTable systemStats = Telemetry.getTable("SystemStats");
    private static final TelemetryTable canStats = systemStats.getTable("CANBus");
    private static final TelemetryTable robot = Telemetry.getTable("Robot");

    /** The CAN bus whose health is logged under SystemStats/CANBus */
    private static final CANBus canBus = Constants.CAN.MECHANISM_BUS;
    /** Reading the bus status isn't free, so do it every 5th loop (10 times a second) */
    private static final int CAN_STATUS_EVERY_N_LOOPS = 5;
    private static int loopCount = 0;

    private static boolean started = false;

    /* Written straight into the .wpilog (not NetworkTables), so the names are exactly these */
    private static BooleanLogEntry enabledEntry;
    private static BooleanLogEntry autonomousEntry;

    /**
     * Starts the log files. Call once, first thing in the Robot constructor, so nothing that
     * happens during startup is missed.
     */
    public static void start() {
        if (started) {
            return;
        }
        started = true;

        /*
         * The .wpilog. On the robot it goes to a USB stick if one is plugged into the controller
         * (preferred: pull the stick after the match), otherwise to the controller's own storage.
         * In the simulator it goes to this project's logs/ folder.
         *
         * Everything in NetworkTables is logged too (that's DataLogManager's default, set here
         * anyway so nobody has to wonder): our Telemetry tables and each Limelight's table.
         */
        DataLogManager.start();
        DataLogManager.logNetworkTables(true);

        // Driver Station state: the control word, the opmode, and the joysticks
        DriverStation.startDataLog(DataLogManager.getLog());

        /*
         * RAIDLogs times everything from when the robot was enabled, and it looks for the entries
         * "DS:enabled" and "DS:autonomous" by exactly those names. WPILib 2027 folded them into
         * "DS:controlWord", so we write the two entries ourselves (see periodic()).
         */
        enabledEntry = new BooleanLogEntry(DataLogManager.getLog(), "DS:enabled");
        autonomousEntry = new BooleanLogEntry(DataLogManager.getLog(), "DS:autonomous");

        /*
         * The .hoot files. Phoenix starts these by itself when the robot is first enabled; nothing
         * is needed here. To also catch the time before the first enable (for example a device
         * that browns out while the robot sits disabled on the field), uncomment:
         */
        // SignalLogger.start();

        // Custom values can go into the hoot too, next to the motor signals they explain. Use it
        // for things that must line up exactly with a motor signal; everything else goes through
        // table.log(...).
        SignalLogger.writeString("RobotLog", "started");

        event("Robot code started");
    }

    /**
     * A table to log into. Each mechanism keeps one as a field: {@code RobotLog.table("Arm")}.
     *
     * @param name the mechanism's name, the same as its class
     */
    public static TelemetryTable table(String name) {
        return Telemetry.getTable(name);
    }

    /**
     * Writes a line into the log (and the console) with the time it happened. For things that
     * happen once and matter later: a state change, an auto step, a sensor that stopped answering.
     * Not for values that change every loop: those go in a table.
     */
    public static void event(String message) {
        DataLogManager.log(message);
    }

    /**
     * Logs the robot-wide numbers. Robot.robotPeriodic calls this once per loop, last.
     *
     * @param loopTimeMs how long this loop's code took, in milliseconds
     */
    public static void periodic(double loopTimeMs) {
        // update() only writes when the value changes, so these cost nothing most loops
        enabledEntry.update(RobotState.isEnabled());
        autonomousEntry.update(RobotState.isAutonomous());

        robot.log("LoopTimeMs", loopTimeMs);
        robot.log("MatchTime (s)", MatchState.getMatchTime());

        systemStats.log("BatteryVoltage", RobotController.getBatteryVoltage());
        systemStats.log("BrownedOut", RobotController.isBrownedOut());
        systemStats.log("CPUTemp (C)", RobotController.getCPUTemp());

        if (loopCount++ % CAN_STATUS_EVERY_N_LOOPS == 0) {
            final var status = canBus.getStatus();
            // (double): RAIDLogs only reads this entry as a double, and Phoenix gives a float
            canStats.log("Utilization", (double) status.BusUtilization);       // 0 to 1
            canStats.log("OffCount", status.BusOffCount);
            canStats.log("ReceiveErrorCount", status.REC);
            canStats.log("TransmitErrorCount", status.TEC);
        }

        /*
         * TODO (season): add robot-wide values here as they come up, for example which auto was
         * picked or whether the robot is in a "manual override" mode. Mechanism values belong in
         * the mechanism.
         */
    }
}
