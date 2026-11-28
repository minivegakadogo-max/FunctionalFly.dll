# Atmosphere Client — Minecraft Java 26.3 / Fabric

A client-only Fabric utility client based on the supplied Atmosphere Base. The project is rebuilt for the unobfuscated Minecraft 26.3 codebase and uses the current Fabric key-mapping and HUD APIs.

## Features

- **ClickGUI:** press `Right Shift` to open the module menu. Click a module to switch it on or off.
- **Auto Sprint:** holds sprint while the forward key is down and the player is not sneaking.
- **ArrayList HUD:** shows the currently enabled modules in the top-right corner.
- **Coordinates:** displays X, Y and Z in the bottom-left corner.
- **Session Stats:** displays elapsed client-session time in the top-right area.
- The GUI does not pause a single-player world.

## Compatibility

- Minecraft Java Edition **26.3**.
- Fabric Loader **0.20.1 or newer**.
- Fabric API **0.167.0+26.3 or newer build for 26.3**.
- Java **25**.

The mod is client-only. It does not install a server component, patch game files, use hard-coded offsets, or bypass server permissions. A multiplayer server remains authoritative over movement and other player abilities.

## Build prerequisites

- JDK 25.
- Gradle 9.8.2 or newer compatible with Fabric Loom 1.19.
- Internet access for the Minecraft, Fabric and Gradle dependencies.

## Build

From this folder, run:

```powershell
gradle build
```

The compiled mod will be written to `build/libs/atmosphere-client-1.0.0.jar`.

A GitHub Actions workflow also builds the project on pushes to its branch and pull requests. The resulting JAR is published as the workflow artifact `atmosphere-client-26.3`.

## Install

1. Install Minecraft Java 26.3.
2. Install Fabric Loader for Minecraft 26.3.
3. Launch Fabric once so the game creates its `mods` directory.
4. Copy `atmosphere-client-1.0.0.jar` into `.minecraft/mods`.
5. Make sure Fabric API for 26.3 is also in `.minecraft/mods`.
6. Launch the Fabric 26.3 profile and enter a world.
7. Press `Right Shift` to open the ClickGUI.

## Offset disclaimer

This project uses Fabric and Minecraft's mapped public client APIs. It contains no guessed addresses, memory offsets, process injection or kernel components.

## License

MIT. See `LICENSE`.
