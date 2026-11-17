# Driver controls

The driver's controls are in `opmodes/teleop/DriveTeleop.java`, listed on the Driver Station as **Teleop › Drive**. The driver uses one Xbox controller on port 0.

| Control | Does |
| --- | --- |
| Left stick | Drive (field-centric) |
| Right stick (X) | Turn |
| Left bumper | Reset which way is "forward" |
| Right trigger (hold) | Intake a game piece |
| Right bumper (hold) | Score, once the robot is in position |
| View (back) button | Stop trusting the Limelights; press again to trust them |

The simulator's keyboard keys for each are in [Controls](../reference/controls.md).

## Driving

The drivetrain's default command drives field-centric from the sticks:

{% code title="DriveTeleop.java" %}
```java
// Drive with the left stick, turn with the right stick
// (X is forward and Y is left in WPILib, so the sticks are negated)
drivetrain.setDefaultCommand(
    drivetrain.applyRequest("Drivetrain.FieldCentricDrive", () ->
        drive.withVelocityX(-controller.getLeftY() * robot.maxSpeed)
            .withVelocityY(-controller.getLeftX() * robot.maxSpeed)
            .withRotationalRate(-controller.getRightX() * robot.maxAngularRate)
    )
);
```
{% endcode %}

The stick values (−1 to 1) are scaled by `robot.maxSpeed` and `robot.maxAngularRate`. The request uses `OpenLoopVoltage`, which feels direct to the driver.

## The superstructure

Teleop starts the state machine, then binds buttons to **requests**:

{% code title="DriveTeleop.java" %}
```java
// The state machine runs the whole time teleop is enabled, and starts from IDLE
RobotModeTriggers.teleop().whileTrue(superstructure.createStateMachine());

// Hold to pick up a game piece
controller.rightTrigger().whileTrue(superstructure.requestIntake());

// Hold to score; the robot scores as soon as it's in position
controller.rightBumper().whileTrue(superstructure.requestScore());
```
{% endcode %}

Buttons never run a mechanism directly. Holding the right trigger only says "the driver wants to intake". The state machine decides what that means right now. See [Requests](../concepts/requests.md).

## Vision

```java
// Press to stop trusting the Limelights; press again to trust them
controller.view().toggleOnTrue(robot.vision.ignore());
```

For when a camera is clearly wrong in a match. See [Vision](vision.md#turning-vision-off).

## Rules for this file

* **Buttons only make requests.** They never run a mechanism directly.
* **One binding per line, with a plain-words comment right above it.** RAIDSystems shows that comment as the button's description on its Controls page, for the drive team to approve. Write it for a driver, not a programmer.
* **Keep the table in the class comment in step with the bindings.**

To add a button, see [Add a button](../how-to/add-a-button.md).

## A second controller

Add it to `Robot.java` next to the first one (keep the `new CommandXboxController(port)` shape: RAIDSystems reads it), add its port to `Constants.Controllers`, then bind its buttons in `DriveTeleop` the same way.
