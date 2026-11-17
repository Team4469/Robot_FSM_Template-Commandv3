---
description: "The starting point for a season's robot code: CTRE swerve, a mechanism state machine, Limelights, logging and a simulator, built on WPILib 2027 and Commands v3."
---

# Robot Template (Commands v3)

The Robot Template is where each season's robot code starts. It is a complete, working robot program that is small on purpose: one swerve drive, two placeholder mechanisms run by a state machine, the Limelights, logging that RAIDLogs and RAIDSystems can read, a simulator, and one example auto. Each part shows the pattern to copy when the real robot needs more.

The source lives in [Team4469/Robot\_FSM\_Template-Commandv3](https://github.com/Team4469/Robot_FSM_Template-Commandv3).

It is built for:

* **WPILib 2027** (alpha 8) with **Commands v3** and opmodes
* **Phoenix 6** (CTRE), with Pro features on
* **LimelightLib 2**
* **Java 25**, the JDK that comes with the WPILib 2027 installer

## The one rule

Everything in this project follows one rule about who may talk to whom:

```mermaid
flowchart LR
    O[Opmodes<br/>teleop buttons, auto steps] -- ask --> S[Superstructure<br/>requests + state machine]
    S -- commands --> M[Mechanisms]
    M --> Motors
    O -- commands --> D[Drivetrain]
```

Opmodes never touch a motor, and mechanisms never look at a controller. Teleop buttons and auto steps make the same requests, so the two can't behave differently. [How the robot code fits together](concepts/README.md) explains why.

## Where to start

<table data-view="cards">
<thead><tr><th></th><th></th><th data-hidden data-card-target data-type="content-ref"></th></tr></thead>
<tbody>
<tr><td><strong>New to the project</strong></td><td>Install the tools, build the code and drive the robot in the simulator.</td><td><a href="getting-started/README.md">getting-started/README.md</a></td></tr>
<tr><td><strong>Learn how it works</strong></td><td>The architecture, Commands v3, opmodes and the request pattern.</td><td><a href="concepts/README.md">concepts/README.md</a></td></tr>
<tr><td><strong>The state machine</strong></td><td>How the superstructure decides what every mechanism does.</td><td><a href="guide/superstructure.md">guide/superstructure.md</a></td></tr>
<tr><td><strong>Starting a season</strong></td><td>Turn the template into this year's robot, step by step.</td><td><a href="how-to/start-a-season.md">how-to/start-a-season.md</a></td></tr>
</tbody>
</table>

## How these docs are organized

| Section | What's in it | Read it when |
| --- | --- | --- |
| [Getting started](getting-started/README.md) | Install, build, run the simulator, tour the files | You're new, or setting up a new laptop |
| [Concepts](concepts/README.md) | The ideas the code is built on | You want to understand *why* the code is shaped this way |
| [Guide](guide/robot-and-constants.md) | One page per part of the robot code, in depth | You're working on that part |
| [How-to](how-to/start-a-season.md) | Step-by-step recipes for common changes | You have a specific job to do |
| [Reference](reference/file-map.md) | Tables to look things up in | You need a name, a button or a log entry |

{% hint style="info" %}
The code is the final word. Every class has a header comment that explains it, and these docs follow those comments closely. If the two ever disagree, trust the code and fix the docs (see [Maintaining these docs](reference/maintaining-these-docs.md)).
{% endhint %}
