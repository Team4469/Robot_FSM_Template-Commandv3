# File map

Every file in the robot code, what it is, and where it's documented. Paths are under `src/main/java/first/robot/`.

| File | What it is | Docs |
| --- | --- | --- |
| [`Robot.java`](https://github.com/Team4469/Robot_FSM_Template-Commandv3/blob/main/src/main/java/first/robot/Robot.java) | Builds everything once; runs the scheduler every loop | [Robot and Constants](../guide/robot-and-constants.md) |
| [`Constants.java`](https://github.com/Team4469/Robot_FSM_Template-Commandv3/blob/main/src/main/java/first/robot/Constants.java) | CAN IDs, ports, Limelight names: the wiring sheet | [Robot and Constants](../guide/robot-and-constants.md#constants.java) |
| [`RobotLog.java`](https://github.com/Team4469/Robot_FSM_Template-Commandv3/blob/main/src/main/java/first/robot/RobotLog.java) | Starts the log files; robot-wide numbers; names RAIDLogs needs | [Logging](../guide/logging.md) |
| [`SwerveTelemetry.java`](https://github.com/Team4469/Robot_FSM_Template-Commandv3/blob/main/src/main/java/first/robot/SwerveTelemetry.java) | Logging for the drivetrain | [Logging](../guide/logging.md#drivetrain-logging) |
| [`generated/TunerConstants.java`](https://github.com/Team4469/Robot_FSM_Template-Commandv3/blob/main/src/main/java/first/robot/generated/TunerConstants.java) | Written by Tuner X. Regenerate it; don't edit it. | [Drivetrain](../guide/drivetrain.md#tunerconstants) |
| [`subsystems/CommandSwerveDrivetrain.java`](https://github.com/Team4469/Robot_FSM_Template-Commandv3/blob/main/src/main/java/first/robot/subsystems/CommandSwerveDrivetrain.java) | The swerve drive, as a Commands v3 mechanism | [Drivetrain](../guide/drivetrain.md) |
| [`subsystems/Mechanism1.java`](https://github.com/Team4469/Robot_FSM_Template-Commandv3/blob/main/src/main/java/first/robot/subsystems/Mechanism1.java) | **Template:** a mechanism that goes to positions | [Mechanisms](../guide/mechanisms.md#mechanism1-goes-to-positions) |
| [`subsystems/Mechanism2.java`](https://github.com/Team4469/Robot_FSM_Template-Commandv3/blob/main/src/main/java/first/robot/subsystems/Mechanism2.java) | **Template:** a mechanism that spins, with a game piece sensor | [Mechanisms](../guide/mechanisms.md#mechanism2-spins) |
| [`subsystems/Vision.java`](https://github.com/Team4469/Robot_FSM_Template-Commandv3/blob/main/src/main/java/first/robot/subsystems/Vision.java) | The Limelights: which estimates to believe | [Vision](../guide/vision.md) |
| [`superstructure/Superstructure.java`](https://github.com/Team4469/Robot_FSM_Template-Commandv3/blob/main/src/main/java/first/robot/superstructure/Superstructure.java) | The state machine that runs the mechanisms together | [The superstructure state machine](../guide/superstructure.md) |
| [`auto/AutoDrive.java`](https://github.com/Team4469/Robot_FSM_Template-Commandv3/blob/main/src/main/java/first/robot/auto/AutoDrive.java) | "Drive to this pose", for autos | [Autonomous](../guide/autonomous.md#autodrive) |
| [`util/Requests.java`](https://github.com/Team4469/Robot_FSM_Template-Commandv3/blob/main/src/main/java/first/robot/util/Requests.java) | The request command pattern | [Requests](../concepts/requests.md) |
| [`simulation/SuperstructureSim.java`](https://github.com/Team4469/Robot_FSM_Template-Commandv3/blob/main/src/main/java/first/robot/simulation/SuperstructureSim.java) | Pretend physics for the mechanisms, laptop only | [Simulation](../guide/simulation.md) |
| [`opmodes/teleop/DriveTeleop.java`](https://github.com/Team4469/Robot_FSM_Template-Commandv3/blob/main/src/main/java/first/robot/opmodes/teleop/DriveTeleop.java) | The driver's controls | [Driver controls](../guide/teleop.md) |
| [`opmodes/auto/ExampleAuto.java`](https://github.com/Team4469/Robot_FSM_Template-Commandv3/blob/main/src/main/java/first/robot/opmodes/auto/ExampleAuto.java) | **Template:** score, fetch a piece, score again | [Autonomous](../guide/autonomous.md) |
| [`opmodes/auto/DoNothingAuto.java`](https://github.com/Team4469/Robot_FSM_Template-Commandv3/blob/main/src/main/java/first/robot/opmodes/auto/DoNothingAuto.java) | The auto that does nothing | [Opmodes](../concepts/opmodes.md#the-smallest-opmode) |
| [`opmodes/utility/SysIdUtility.java`](https://github.com/Team4469/Robot_FSM_Template-Commandv3/blob/main/src/main/java/first/robot/opmodes/utility/SysIdUtility.java) | Drivetrain characterization | [Drivetrain](../guide/drivetrain.md#characterization-sysid) |

`src/main/java/first/Main.java` starts the robot program. Don't change it.
