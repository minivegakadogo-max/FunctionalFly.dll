# PrimeClient

A client-side Fabric mod for Minecraft Java 26.3. The interface and HUD use a blue PrimeClient theme.

## Features

- **ClickGUI:** press `Right Shift` to open the module menu.
- **KillAura:** selects the nearest living entity within 3.2 blocks, rotates toward it, and attacks when the vanilla attack cooldown is ready.
- **Fly:** toggles the local player flight ability flags and restores the values captured when the module was enabled.
- **AutoSprint:** keeps sprint enabled while the player is alive.
- **EntityESP:** highlights nearby living entities with the vanilla glowing outline.
- **HUD:** displays the blue PrimeClient name and enabled modules.

## Compatibility

- Minecraft Java Edition **26.3**.
- Fabric Loader **0.20.1 or newer**.
- Fabric API **0.166.2+26.3 or newer**.
- Java **25**.

The project uses the official unobfuscated names for Minecraft 26.3. It does not use memory offsets, injection, or anti-cheat bypasses.

## Build

Install JDK 25 and Gradle 9.8.2, then run from this directory:

```powershell
gradle --no-daemon clean build
```

The compiled mod is written to `build/libs/PrimeClient-1.0.0.jar`.

A GitHub Actions workflow builds the mod on pushes to the `primeclient` branch and publishes the JAR as an Actions artifact named `PrimeClient-Minecraft-26.3-Fabric`.

## Usage

1. Install Fabric Loader for Minecraft 26.3.
2. Install a matching Fabric API JAR.
3. Copy `PrimeClient-1.0.0.jar` into `.minecraft/mods`.
4. Launch the Fabric 26.3 profile.
5. Press `Right Shift` in a world to open the menu.

Use combat and movement modules only in single-player or on servers that explicitly allow them. Minecraft servers remain authoritative: a remote server can reject attacks or overwrite player abilities. In particular, Fly cannot grant survival flight on a server that does not permit it.

## Offset disclaimer

PrimeClient does not depend on hard-coded offsets. It calls Minecraft 26.3 and Fabric APIs directly. API names and behavior can change in later Minecraft versions, so a newer release may need a port.
