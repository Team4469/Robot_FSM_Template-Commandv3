# Glossary

| Term | Meaning |
| --- | --- |
| **AprilTag** | A printed square marker on the field. The Limelights see them and work out where the robot is. |
| **Command** | A piece of robot behavior that runs over time, like "move the arm to 60°" or "drive to this pose". See [Commands v3 in this project](../concepts/commands-v3.md). |
| **Coroutine** | The way Commands v3 writes a command with steps: an ordinary method that calls `coroutine.yield()` to wait for the next loop. |
| **Default command** | The command a mechanism runs when nothing else is using it. The drivetrain's is "drive from the joysticks". |
| **FOC** | Field Oriented Control. A Phoenix Pro feature that gives a motor about 15% more torque. |
| **Hoot file (`.hoot`)** | CTRE's log file: every signal of every CTRE device, written by Phoenix on its own. |
| **Mechanism** | A part of the robot with its own motors, that only one command may use at a time. The Commands v3 name for a subsystem. See [Mechanisms](../guide/mechanisms.md). |
| **MegaTag 1 / MegaTag 2** | The two ways a Limelight works out the robot's pose: from tags alone, or from tags plus the gyro heading. See [Vision](../guide/vision.md#megatag-1-and-megatag-2). |
| **Motion Magic** | A CTRE control mode: a smooth, speed-limited move to a position, run inside the motor controller. |
| **Opmode** | One thing the robot can do (a teleop, an auto, a utility), listed on the Driver Station. See [Opmodes](../concepts/opmodes.md). |
| **Pose** | Where the robot is on the field: x, y, and which way it's facing. |
| **Preload** | The game piece the robot starts a match holding. The simulator starts with one. |
| **Request** | A command that holds up a flag while someone wants something. Buttons and autos make requests; the state machine acts on them. See [Requests](../concepts/requests.md). |
| **State** | What the superstructure is doing right now: IDLE, INTAKING, HOLDING or SCORING. Each state is one command that tells every mechanism what to do. |
| **State machine** | A set of states and the transitions between them. The superstructure is one. See [The superstructure state machine](../guide/superstructure.md). |
| **Superstructure** | Every mechanism except the drivetrain, run together by one state machine. |
| **SysId** | WPILib's tool for measuring how a mechanism responds to voltage, to calculate its gains. |
| **Transition** | A rule for when the state machine moves from one state to another. |
| **Trust (standard deviation)** | How far off we expect a vision estimate to be, in meters. Bigger means believe it less. |
| **Tuner X** | CTRE's app for configuring and testing CTRE devices. It also generates `TunerConstants.java` for the swerve drive. |
| **WPILog (`.wpilog`)** | WPILib's log file: everything the code logs, everything in NetworkTables, and the Driver Station state. |
