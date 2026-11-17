# Install and build

The template is a standard WPILib Gradle project. If you can build any WPILib 2027 project, you can build this one.

## What you need

| Tool | Version | Where it comes from |
| --- | --- | --- |
| WPILib | 2027 (alpha 8) | The WPILib installer. It also installs VS Code and the JDK. |
| Java | 25 | Comes with the WPILib 2027 installer. Don't install a separate one. |
| Git | Any recent | [git-scm.com](https://git-scm.com/) or GitHub Desktop |

The vendor libraries (Commands v3, Phoenix 6 and LimelightLib) are already in the `vendordeps/` folder. Gradle downloads them on the first build, so that build needs internet.

## Get the code

```bash
git clone https://github.com/Team4469/Robot_FSM_Template-Commandv3.git
```

Open the folder in WPILib VS Code (**File › Open Folder**). VS Code picks up the Java settings from `.vscode/` on its own.

## Build

From the project folder:

```bash
./gradlew build
```

On Windows, use `gradlew.bat build`. In VS Code you can also use the WPILib menu (the **W** icon) › **Build Robot Code**.

A build compiles the code and runs the tests. If it ends with `BUILD SUCCESSFUL`, you're ready for the [simulator](simulator.md).

## Deploy to a robot

With the laptop connected to the robot:

```bash
./gradlew deploy
```

The team number comes from `.wpilib/wpilib_preferences.json` (it's `4469`). Anything in `src/main/deploy/` is copied onto the robot controller too.

{% hint style="danger" %}
Every CAN ID, gear ratio, gain and position in the template is a placeholder. Read [Before the real robot](../how-to/before-the-real-robot.md) before you enable it on real hardware.
{% endhint %}

## If the build fails

### "invalid source release: 25"

Gradle found an older Java instead of the one WPILib installed. Tell Gradle where the WPILib JDK is by adding this line to `~/.gradle/gradle.properties` (create the file if it doesn't exist):

```properties
org.gradle.java.installations.paths=/Users/<you>/wpilib/2027_alpha7/jdk
```

Change the path to match your WPILib install folder. On Windows it's usually `C:\Users\Public\wpilib\2027_alpha7\jdk`.

### Vendor dependencies won't download

The first build needs internet to fetch WPILib and the vendor libraries. Once they're cached, offline builds work. If you're on a school network that blocks Maven, build once at home.

More problems and fixes are in [Troubleshooting](../reference/troubleshooting.md).
