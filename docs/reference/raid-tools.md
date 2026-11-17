# RAIDSystems and RAIDLogs rules

Two RAID apps read this project, and a few lines of code are shaped the way they are so those apps can understand them. If you change these lines, keep the shape.

## RAIDSystems

RAIDSystems draws the robot's electrical and programming schematic. Its **Sync code** button reads the code itself:

| It reads | From | Keep it like this |
| --- | --- | --- |
| Devices | Every `new TalonFX(ID, BUS)` (and CANcoder, CANrange, ...) | One plain line per device, with ID and bus taken from `Constants` |
| Which mechanism a device belongs to | The class the device is created in | Create each device in the mechanism class that owns it |
| IDs | `Constants.java` | `public static final int NAME = number;` with no math or lookups |
| Buses | `Constants.java` | `public static final CANBus NAME = new CANBus("name");`. `new CANBus()` is the controller's bus, which RAIDSystems calls "rio". |
| Controllers | `Robot.java` | `new CommandXboxController(port)` |
| Button descriptions | The comment right above each binding in `DriveTeleop.java` | One binding per line; a plain-words comment above it, written for a driver |

To preview what RAIDSystems will find without pushing, run this in the RAIDSystems project:

```bash
bun scripts/parse-local.ts <path to this project>
```

## RAIDLogs

RAIDLogs reads match logs to find problems. It finds entries by how their names **end**, so keep these exactly as written:

| Entry | Logged in | Used for |
| --- | --- | --- |
| `DS:enabled`, `DS:autonomous` | `RobotLog.java` | Timing everything from enable |
| `SystemStats/BatteryVoltage`, `SystemStats/BrownedOut` | `RobotLog.java` | Battery and brownout checks |
| `SystemStats/CANBus/...` | `RobotLog.java` | CAN checks |
| `Robot/LoopTimeMs` | `RobotLog.java` | Loop overrun check |
| `Superstructure/State` | `Superstructure.java` | What the robot was doing when something went wrong |
| `Drive/Pose`, `Drive/MeasuredSpeeds`, `Drive/CommandedSpeeds` | `SwerveTelemetry.java` | Pose, and drivetrain not doing what it's told |
| `/limelight.../...` | Each Limelight, automatically | Vision checks |

Limelight names must start with `limelight` for RAIDLogs to find them.

If a name must change, a programmer can map it by hand in **RAIDLogs › Event setup › Signals**.

## Names that match across tools

Name each mechanism's logging table after its class (`RobotLog.table("Arm")` in `Arm.java`). RAIDSystems names mechanisms by class too, so the log, the schematic and the code all use one name.
