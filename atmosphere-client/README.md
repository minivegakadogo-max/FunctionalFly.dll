# PrimeClient 2.5.1 — Minecraft Java 26.3 / Fabric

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

### Visual
- **ESP:** 3D boxes around nearby players and living mobs. The **Through Walls** option uses a custom no-depth render pipeline. Both normal and see-through outlines use dedicated render types forced into the solid model phase so they never enter the OIT pass without OIT pipelines. The old gizmo `lines` RenderType submission has been removed.
- **XRay:** removes non-ore block model geometry and fluid geometry from client chunk rendering, while keeping ore models and their textures visible. It also disables solid-terrain occlusion for hidden blocks and forces ore faces to render. Chunk geometry is rebuilt when XRay is toggled. No separate Through Walls setting is present.

XRay works only with block states and chunks already received by the client. A server-side anti-XRay system may replace or hide ore states before the client receives them.

### Movement
- **NoFall:** changes the on-ground flag in outgoing movement packets while the local player is falling. This can prevent fall damage on permissive servers, including some anarchy servers. It is not guaranteed on every server: server-side movement validation or anti-cheat may reject the spoof, correct the player, or still apply damage.

### Other modules
- **KillAura:** adjustable target-selection range from 2.5 to 15 blocks, APS, minimum attack charge, player/mob filters, line-of-sight filter and optional rotation. The server still enforces its own reach and attack checks.
- **Fly:** uses the normal flight ability state. A multiplayer server can deny or reset flight.
- **Auto Sprint:** sprint while moving forward and not sneaking.
- **AutoEat:** selects the most nourishing food in the hotbar when hunger reaches the configurable threshold.
- **Seed:** displays the integrated single-player seed; the actual world seed is normally unavailable from remote multiplayer servers.

## Compatibility

- Minecraft Java Edition **26.3**.
- Fabric Loader **0.20.1 or newer**.
- Fabric API compatible with Minecraft **26.3**.
- Java **25**.

## Build

Prerequisites: JDK 25, Gradle 9.8.2 or newer compatible with Fabric Loom 1.19, and internet access.

From this directory:

```powershell
gradle --no-daemon clean build
```

The compiled mod is written to:

`build/libs/prime-client-2.5.1.jar`

GitHub Actions also builds the project and uploads an artifact named `prime-client-26.3`.

## Install

1. Install Minecraft Java 26.3.
2. Install Fabric Loader for Minecraft 26.3.
3. Put a compatible Fabric API 26.3 jar in `.minecraft/mods`.
4. Copy `prime-client-2.5.1.jar` into `.minecraft/mods`.
5. Launch the Fabric 26.3 profile.
6. Press **Right Shift** to open PrimeClient.

## Offset disclaimer

PrimeClient uses Fabric and Minecraft's mapped public client APIs. It contains no guessed addresses, memory offsets, process injection or kernel components.

## License

MIT. See `LICENSE`.
