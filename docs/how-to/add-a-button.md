# Add a button

Buttons live in `opmodes/teleop/DriveTeleop.java`. Every button makes a **request**; it never runs a mechanism directly.

{% stepper %}
{% step %}
## Make sure there's a request for it

If the button asks the superstructure for something new, add the request first. See [Add a state](add-a-state.md#add-a-request-if-someone-triggers-it).
{% endstep %}

{% step %}
## Bind it, with a comment for the driver

Add one binding, with a plain-words comment right above it:

{% code title="DriveTeleop.java" %}
```java
// Hold to shoot; the robot shoots as soon as it's aimed
controller.leftTrigger().whileTrue(superstructure.requestShoot());
```
{% endcode %}

RAIDSystems shows that comment as the button's description on its Controls page, for the drive team to approve. Write it for a driver, not a programmer.

Pick the binding that matches how the driver should use it:

| Binding | The request is up... |
| --- | --- |
| `whileTrue` | while the button is held |
| `toggleOnTrue` | from one press until the next |
| `onTrue` | once, when pressed (for commands that finish by themselves) |
{% endstep %}

{% step %}
## Update the controls table

Update the table in `DriveTeleop`'s class comment, the README, and [Controls](../reference/controls.md).
{% endstep %}

{% step %}
## Map a simulator key

To test it on a keyboard, open the simulator, map a key to the new button in the keyboard joystick settings, and close the simulator so it saves `simgui-ds.json`. Commit that file.
{% endstep %}
{% endstepper %}

{% hint style="warning" %}
Don't bind a mechanism command (`mechanism1.goTo(...)`) to a button. It would fight the state machine for the mechanism, and teleop would behave differently from auto. If you need a manual override, add it as a state with its own request.
{% endhint %}
