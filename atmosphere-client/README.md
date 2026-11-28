# Atmosphere Client — Minecraft Java 26.3 / Fabric

A client-only Fabric utility client built for Minecraft Java 26.3. The interface follows a compact multi-column module ClickGUI with dark category panels, violet active rows, and a right-aligned module HUD.

## Features

### ClickGUI
- Press **Right Shift** to open the five-column module menu.
- Click a row to enable or disable its module.
- Press Escape to close the menu.
- Categories: Combat, Movement, Player, Visual and Misc.

### Modules

- **KillAura:** automatically attacks the nearest visible player within vanilla melee reach, using the normal client interaction flow and attack cooldown.
- **Fly:** enables the player's normal flight abilities in an integrated single-player world. It can also use flight when the connected server has already granted it (for example Creative mode).
- **AutoEat:** chooses the most nourishing food in the hotbar and starts eating when hunger is 16 or lower.
- **ESP:** applies Minecraft's glowing outline to other players on the client.
- **Seed:** displays the integrated single-player world's seed. Remote multiplayer servers do not generally send the actual world-generation seed to clients, so the module reports it as unavailable there.
- **Auto Sprint:** holds sprint while moving forward and not sneaking.
- **ArrayList HUD:** shows enabled modules in the top-right.
- **Coordinates:** displays X, Y and Z in the bottom-left.
- **Session Stats:** displays elapsed client-session time.

## Compatibility

- Minecraft Java Edition **26.3**.
- Fabric Loader **0.20.1 or newer**.
- Fabric API **0.167.0+26.3 or a compatible 26.3 build**.
- Java **25**.

The mod is client-only. Multiplayer servers remain authoritative over player movement and attacks. Fly cannot grant survival flight on a remote server that does not permit it. KillAura uses vanilla interaction packets and remains subject to server-side reach, cooldown and anti-cheat checks. ESP only highlights entities the client has already received from the server.

## Build prerequisites

- JDK 25.
- Gradle 9.8.2 or newer compatible with Fabric Loom 1.19.
- Internet access for the Minecraft, Fabric and Gradle dependencies.

## Build

From this folder, run:

```powershell
gradle --no-daemon clean build
```

The compiled mod is written to:

`build/libs/atmosphere-client-1.1.0.jar`

GitHub Actions also builds this branch and publishes the compiled JAR as the workflow artifact `atmosphere-client-26.3`.

## Install

1. Install Minecraft Java 26.3.
2. Install Fabric Loader for Minecraft 26.3.
3. Launch Fabric once so the game creates its `mods` directory.
4. Copy `atmosphere-client-1.1.0.jar` into `.minecraft/mods`.
5. Add Fabric API for 26.3 to the same `mods` directory.
6. Launch the Fabric 26.3 profile and enter a world.
7. Press **Right Shift** to open the ClickGUI.

## Offset disclaimer

This project uses Fabric and Minecraft's mapped public client APIs. It contains no guessed addresses, memory offsets, process injection or kernel components.

## License

MIT. See `LICENSE`.
