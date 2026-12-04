# Disclaimer
This repo is fully AI written with human steering to drive to a simple FSM template. RAID Robotics takes no responsibility for the accuracy or structure of this code. 


# Robot Template (Commands v3)

A starting point for a season's robot code: a CTRE swerve drive, two placeholder mechanisms run
by a state machine, Limelights, logging that RAIDLogs and RAIDSystems can read, a simulator
setup, and an example auto. Everything is small on purpose, so each part shows the pattern to
copy when the real robot needs more.

Built for WPILib 2027 (alpha 8), Commands v3, Phoenix 6 (Pro features on) and LimelightLib 2.

The full documentation is in [`docs/`](docs/README.md), published to the team's RAID Docs
GitBook site (see [Maintaining these docs](docs/reference/maintaining-these-docs.md)).

## Where things are

Start with [`Robot.java`](src/main/java/first/robot/Robot.java): its header has the same map
with more detail.

| File | What it is |
|---|---|
| `Robot.java` | Builds everything once; runs the scheduler every loop |
| `Constants.java` | CAN IDs, ports, Limelight names: the wiring sheet |
| `RobotLog.java` | Logging: starts the log files, robot-wide numbers, the list of names RAIDLogs needs |
| `SwerveTelemetry.java` | Logging for the drivetrain |
| `generated/TunerConstants.java` | Written by Tuner X. Regenerate it; don't edit it |
| `subsystems/Mechanism1.java` | **Template:** a mechanism that goes to positions (arm, elevator, wrist) |
| `subsystems/Mechanism2.java` | **Template:** a mechanism that spins (intake, rollers) with a game piece sensor |
| `subsystems/Vision.java` | The Limelights: which camera estimates to believe, fed to the drivetrain's position estimate |
| `superstructure/Superstructure.java` | The state machine that runs the mechanisms together |
| `auto/AutoDrive.java` | "Drive to this pose", for autos |
| `util/Requests.java` | The "request" command pattern that buttons and autos use |
| `simulation/SuperstructureSim.java` | Pretend physics for the mechanisms, laptop only |
| `opmodes/teleop/DriveTeleop.java` | The driver's controls |
| `opmodes/auto/ExampleAuto.java` | **Template:** score, fetch a piece, score again |
| `opmodes/auto/DoNothingAuto.java` | The auto that does nothing |
| `opmodes/utility/SysIdUtility.java` | Drivetrain characterization |

The one rule that holds it together:

```
opmodes ──ask──▶ Superstructure (requests) ──commands──▶ mechanisms ──▶ motors
opmodes ──commands──▶ drivetrain
```

Opmodes never touch a motor, and mechanisms never look at a controller. Teleop buttons and auto
steps make the same requests, so the two can't behave differently.

## The state machine

```
IDLE      ──intake requested (no piece)──▶ INTAKING
IDLE      ──a piece shows up─────────────▶ HOLDING   (a preload)
INTAKING  ──piece is in──────────────────▶ HOLDING
INTAKING  ──intake request ends──────────▶ IDLE
HOLDING   ──score requested, and in place▶ SCORING
HOLDING   ──piece fell out───────────────▶ IDLE
SCORING   ──piece is out─────────────────▶ IDLE
```

## Controls (Xbox controller, port 0)

| Button | Does | Simulator key |
|---|---|---|
| Left stick | Drive (field-centric) | W / A / S / D |
| Right stick (X) | Turn | Q / E |
| Left bumper | Reset which way is "forward" | R |
| Right trigger (hold) | Intake a game piece | Space |
| Right bumper (hold) | Score, once the robot is in position | F |
| View (back) button | Stop trusting the Limelights / trust them again | |

## Try it in the simulator

```bash
./gradlew run
```

1. In the simulator window, drag **Keyboard 0** (or a real controller) onto **Joystick 0**. The
   keys above are saved in `simgui-ds.json`. (The simulator rewrites that file when it closes;
   `git checkout simgui-ds.json` brings the keys back.)
2. Pick an opmode and enable:
   - **Teleop › Drive**: the robot starts with a game piece (a preload). Hold F to score it,
     hold Space to intake another.
   - **Autonomous › Example: Score, Fetch, Score**: watch it run the whole routine.
3. Open **NetworkTables › Telemetry**:
   - **Superstructure › Drawing**: the robot from the side. The bar across the top is the state
     (gray IDLE, green INTAKING, blue HOLDING, red SCORING); the white tip is the game piece.
   - **Drive › Field**: the robot on the field.

The game piece is pretend: with Mechanism 1 in its intake position, running Mechanism 2 inward
for a moment makes one appear; running it outward makes it leave. The simulator writes real log
files to `logs/`, with the same entries as the robot, so logging can be checked without a robot.

## Logging

[`RobotLog.java`](src/main/java/first/robot/RobotLog.java) explains all of it. In short:

- **`.wpilog`** (WPILib): everything our code logs with `table.log(...)`, plus the Limelights'
  NetworkTables data and the Driver Station state.
- **`.hoot`** (CTRE): every signal of every motor and sensor, written by Phoenix on its own.

Upload both to RAIDLogs after a match (`bun run hoots <folder>` in RAIDLogs converts the hoot
files). Search the code for `LOGGING:` to find every place values are logged, and where to add
more. RAIDLogs finds these entries by name, so don't rename them:

| Entry | Logged in |
|---|---|
| `DS:enabled`, `DS:autonomous` | `RobotLog.java` |
| `SystemStats/BatteryVoltage`, `SystemStats/BrownedOut`, `SystemStats/CANBus/...` | `RobotLog.java` |
| `Robot/LoopTimeMs` | `RobotLog.java` |
| `Superstructure/State` | `Superstructure.java` |
| `Drive/Pose`, `Drive/MeasuredSpeeds`, `Drive/CommandedSpeeds` | `SwerveTelemetry.java` |
| `/limelight.../...` | Each Limelight publishes it; logged automatically |

RAIDSystems reads the code itself (**Sync code**): devices from the `new TalonFX(ID, BUS)` lines
in each mechanism, IDs and buses from `Constants.java`, and each button's description from the
comment above its binding in `DriveTeleop.java`. To preview what it will find, from the
RAIDSystems project: `bun scripts/parse-local.ts <this folder>`.

## Starting a season from this template

1. Copy the folder, rename it, and set the team number in `.wpilib/wpilib_preferences.json`.
2. Regenerate `generated/TunerConstants.java` with Tuner X for the new drivetrain.
3. Search for `TODO`: every placeholder (IDs, ratios, gains, positions, field size, poses) is
   marked.
4. For each real mechanism, copy `Mechanism1.java` or `Mechanism2.java`, rename it, add its IDs
   to `Constants.java`, add it to `Superstructure.java` (a field, and a line in every state) and
   to `SuperstructureSim.java`.
5. Add states and requests to the superstructure as the game needs them; the checklist is in
   `Superstructure.java`'s header.
6. Copy `ExampleAuto.java` for each auto.

`SimpleSuperstructure-v3` is the worked example of where this leads: four mechanisms, seven
states, a Fused CANcoder arm on torque control, and safety limits between mechanisms.

## Before running on a real robot

- Every CAN ID, port, gear ratio, gain, position and current limit is a placeholder.
- Phoenix Pro: the mechanisms use FOC (`withEnableFOC(true)`). Without a Pro license the motors
  still run, without FOC, and report an unlicensed-feature fault.
- Mechanism 1 has no absolute sensor: it assumes it's stowed when the code starts.
- Limelights: `Constants.Vision.CAMERAS` has the 2026 robot's two cameras and mounting
  positions. Change them, and upload the AprilTag map to each camera. The filters and trust
  numbers in `Vision.java` are 2026's too; autos ignore the cameras, as in 2026.
- Autos: `AutoDrive` assumes the field is rotated 180° between alliances, with the 2026 field
  size. Check both when the 2027 game is released.

Gradle needs Java 25 (the JDK that comes with the WPILib 2027 installer). If `./gradlew` says
"invalid source release: 25", add this line to `~/.gradle/gradle.properties`:

```
org.gradle.java.installations.paths=/Users/<you>/wpilib/2027_alpha7/jdk
```
