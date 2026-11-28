# PrimeClient — Minecraft Java 26.3 / Fabric

PrimeClient is a client-side Fabric mod for Minecraft Java 26.3 with a dark navy, blue, royal-blue and light-blue interface.

## ClickGUI

- Press **Right Shift** to open or close the ClickGUI.
- Drag a category header to move that category panel independently.
- **Left-click** a module row to enable or disable it.
- **Right-click** a module row to expand its settings.
- Click boolean and mode settings to change them.
- Click and drag number-setting bars to adjust values.
- Press **Escape** to close the menu.

## Modules

### Combat
- **KillAura:** nearest configured living target, adjustable range, APS cap, minimum attack charge, player/mob filters, line-of-sight filter and optional rotation. It uses vanilla attack interactions and server reach/cooldown checks.

### Movement
- **Fly:** uses the normal flight ability state. A multiplayer server can still deny or reset flight.
- **Auto Sprint:** sprint while moving forward and not sneaking.
- **NoFall:** resets fall distance for the integrated single-player server when falling past the configurable threshold. Remote multiplayer servers calculate fall damage on their own server and are not changed by this client-only module.

### Player
- **AutoEat:** selects the most nourishing food in the hotbar when hunger reaches the configurable threshold.

### Visual
- **ESP:** 3D player/mob boxes rendered by the 26.3 level-render gizmo phase.
- **XRay:** scans already-loaded nearby chunks and draws ore outlines through terrain. Radius and ore filters are configurable.
- **ArrayList HUD**, **Coordinates**, and **Session Stats**.

### Misc
- **Seed:** displays the integrated single-player seed. The actual world seed is normally unavailable from remote multiplayer servers.

## Compatibility

- Minecraft Java Edition **26.3**.
- Fabric Loader **0.20.1 or newer**.
- Fabric API compatible with Minecraft **26.3**.
- Java **25**.

The client does not bypass server authority. KillAura remains subject to server-side reach, line-of-sight, attack cooldown and anti-cheat checks. Fly and NoFall cannot override remote server rules. ESP and XRay can only display entities and blocks already present in the client world.

## Build

Prerequisites: JDK 25, Gradle 9.8.2 or newer compatible with Fabric Loom 1.19, and internet access.

From this directory:

```powershell
gradle --no-daemon clean build
```

The compiled mod is written to:

`build/libs/prime-client-2.1.0.jar`

GitHub Actions also builds the project and uploads an artifact named `prime-client-26.3`.

## Install

1. Install Minecraft Java 26.3.
2. Install Fabric Loader for Minecraft 26.3.
3. Put a compatible Fabric API 26.3 jar in `.minecraft/mods`.
4. Copy `prime-client-2.1.0.jar` into `.minecraft/mods`.
5. Launch the Fabric 26.3 profile.
6. Press **Right Shift** to open PrimeClient.

## Offset disclaimer

PrimeClient uses Fabric and Minecraft's mapped public client APIs. It contains no guessed addresses, memory offsets, process injection or kernel components.

## License

MIT. See `LICENSE`.
