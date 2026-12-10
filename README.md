# Critimer (Fabric, Minecraft 1.21.11)

Client-side mod. Hits the player under your crosshair at full attack charge, and times jump crits.

**Not yet compiled or tested in game.**

## Controls (rebind under Options > Controls)
- R: auto hit on/off (starts off)
- K: also hit mobs, so you can test it alone

## How it behaves
- Standing or walking: hits as soon as the attack is fully charged.
- Jumping: waits while you rise, then hits on the way down for a crit.
- Holding jump: saves the charge for the next jump.
- Sprinting: releases sprint near the top of the jump, because sprint hits can't crit.
- Swords and axes only. Skips teammates, and does nothing while you eat or block.
- It never aims for you or adds reach.

## Build
1. Install JDK 21.
2. In this folder run `gradlew.bat build` (Windows) or `./gradlew build` (Mac/Linux).
3. The jar is `build/libs/critimer-1.0.0.jar`.

No JDK? Push this folder to a GitHub repository; the included workflow builds it.
Download `critimer-jar` from the run under the Actions tab.

## Install
Install Fabric Loader for 1.21.11, then put Fabric API and the jar in your `mods` folder.

## Rules
Most public servers ban automated attacking. Use it only where it is allowed.
