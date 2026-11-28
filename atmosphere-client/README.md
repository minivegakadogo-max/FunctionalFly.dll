# PrimeClient — Minecraft Java 26.3 / Fabric

PrimeClient is a client-side Fabric mod for Minecraft Java 26.3. It replaces the former Atmosphere Client branding with a dark navy and bright-blue interface.

## ClickGUI

- Press **Right Shift** to open or close the ClickGUI.
- Drag a category header to move that category panel independently.
- **Left-click** a module row to enable or disable it.
- **Right-click** a module row to expand its settings.
- Click boolean and mode settings to change them.
- Click and drag number-setting bars to adjust values.
- Press **Escape** to close the menu.

The panel positions are remembered while the current game process is running.

## Modules

### Combat
- **KillAura:** nearest configured living target, adjustable range, APS cap, minimum attack charge, player/mob filters, line-of-sight filter and optional rotation. It uses vanilla attack interactions and server reach/cooldown checks.

### Movement
- **Fly:** uses the normal flight ability state. A multiplayer server can still deny or reset flight.
- **Auto Sprint:** sprint while moving forward and not sneaking.

### Player
- **AutoEat:** selects the most nourishing food in the hotbar when hunger reaches the configurable threshold.

### Visual
- **ESP:** 3D player/mob boxes rendered by the 26.3 level-render gizmo phase, rather than mutating entity glow metadata.
- **XRay:** scans already-loaded nearby chunks and draws ore outlines through terrain. Radius and ore filters are configurable. It does not force-load chunks or alter blocks.
- **ArrayList HUD**, **Coordinates**, and **Session Stats**.

### Misc
- **Seed:** displays the integrated single-player seed. The actual world seed is normally unavailable from remote multiplayer servers.

## Compatibility

- Minecraft Java Edition **26.3**.
- Fabric Loader **0.20.1 or newer**.
- Fabric API compatible with Minecraft **26.3**.
- Java **25**.

The client does not bypass server authority. KillAura remains subject to server-side reach, line-of-sight, attack cooldown and anti-cheat checks. Fly cannot grant survival flight on a remote server that does not permit it. ESP and XRay can only display entities and blocks already present in the client world.

## Build

Prerequisites: JDK 25, Gradle 9.8.2 or newer compatible with Fabric Loom 1.19, and internet access.

From this directory:

```powershell
gradle --no-daemon clean build
```

The compiled mod is written to:

`build/libs/prime-client-2.0.0.jar`

GitHub Actions also builds the project and uploads an artifact named `prime-client-26.3`.

## Install

1. Install Minecraft Java 26.3.
2. Install Fabric Loader for Minecraft 26.3.
3. Put a compatible Fabric API 26.3 jar in `.minecraft/mods`.
4. Copy `prime-client-2.0.0.jar` into `.minecraft/mods`.
5. Launch the Fabric 26.3 profile.
6. Press **Right Shift** to open PrimeClient.

## Offset disclaimer

PrimeClient uses Fabric and Minecraft's mapped public client APIs. It contains no guessed addresses, memory offsets, process injection or kernel components.

## License

MIT. See `LICENSE`.
