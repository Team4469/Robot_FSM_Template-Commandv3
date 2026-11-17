# Controls

## Teleop › Drive

One Xbox controller on Driver Station port 0.

| Control | Does | Simulator key |
| --- | --- | --- |
| Left stick | Drive (field-centric) | W / A / S / D |
| Right stick (X) | Turn | Q / E |
| Left bumper | Reset which way is "forward" | R |
| Right trigger (hold) | Intake a game piece | Space |
| Right bumper (hold) | Score, once the robot is in position | F |
| View (back) button | Stop trusting the Limelights / trust them again | |

Bindings are in `DriveTeleop.java`. See [Driver controls](../guide/teleop.md).

## Utility › SysId Drivetrain

| Hold | Runs |
| --- | --- |
| View + Y | Dynamic, forward |
| View + X | Dynamic, reverse |
| Menu + Y | Quasistatic, forward |
| Menu + X | Quasistatic, reverse |

See [Drivetrain](../guide/drivetrain.md#characterization-sysid).

## Simulator keyboard

The keyboard mapping is saved in `simgui-ds.json`. To use it, drag **Keyboard 0** onto **Joystick 0** in the simulator. If the simulator overwrites the file and the keys stop working, run:

```bash
git checkout simgui-ds.json
```
