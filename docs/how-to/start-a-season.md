# Start a season from the template

When the new game is released, this is how the template becomes this year's robot code.

{% stepper %}
{% step %}
## Copy and rename

Make a new repository from the template (or copy the folder), and give it this year's name. Check the team number in `.wpilib/wpilib_preferences.json`.
{% endstep %}

{% step %}
## Regenerate the drivetrain

Generate `generated/TunerConstants.java` with Tuner X for the new drivetrain, and replace the file. Don't hand-edit it. See [Drivetrain](../guide/drivetrain.md#tunerconstants).
{% endstep %}

{% step %}
## Work through the TODOs

Search the project for `TODO`. Every placeholder (IDs, ratios, gains, positions, field size, poses) is marked. `TODO (season)` marks things that depend on the game.
{% endstep %}

{% step %}
## Build the real mechanisms

For each real mechanism, copy `Mechanism1.java` or `Mechanism2.java`, rename it, and add it to the superstructure and the simulator. See [Add a mechanism](add-a-mechanism.md). Delete the placeholders once nothing uses them.
{% endstep %}

{% step %}
## Shape the state machine to the game

Add states and requests as the game needs them. See [Add a state](add-a-state.md) and [Add a button](add-a-button.md).
{% endstep %}

{% step %}
## Write the autos

Copy `ExampleAuto.java` for each auto. See [Write an auto](write-an-auto.md).
{% endstep %}

{% step %}
## Get ready for the real robot

Go through [Before the real robot](before-the-real-robot.md) before you enable anything.
{% endstep %}
{% endstepper %}

{% hint style="info" %}
`SimpleSuperstructure-v3` is a worked example of where this leads: four mechanisms, seven states, a Fused CANcoder arm on torque control, and safety limits between mechanisms. Look there when you need a pattern the template doesn't show.
{% endhint %}

## Things that depend on the game

| What | Where |
| --- | --- |
| Field size | `Constants.Field` |
| How the field mirrors between alliances | `AutoDrive.forAlliance` |
| Which AprilTags to trust | `Constants.Vision.TAG_IDS` |
| Field-specific vision rules (like 2026's bump) | `Vision.reasonToReject` |
| Robot-wide values worth logging | `RobotLog.periodic` |
