# PrimeClient 2.5.4 — Minecraft Java 26.3 / Fabric

PrimeClient is a client-side Fabric mod for Minecraft Java 26.3 with a dark navy, blue, royal-blue and light-blue interface.

## ClickGUI

- Press **Right Shift** to open or close the ClickGUI.
- Drag a category header to move that category panel independently.
- **Left-click** a module row to enable or disable it.
- Click the **gear at the right edge** or **right-click** a module row to open its settings. Expanded panels stay open during the game session.
- Click boolean settings to toggle them. Click modes to cycle; right-click a mode to cycle backwards.
- Click and drag number-setting bars to adjust values. XRay rebuilds loaded chunk geometry when its filters change.
- Press **Escape** to close the menu.

## Modules

### Visual
- **ESP:** forces Minecraft's native outline query for nearby players and living mobs. Configure range, players, mobs and invisible targets in the module settings. No custom color-attachment or RenderType pipeline is used.
- **XRay:** uses Fabric 26.3's Indigo quad transformation path, not vanilla ModelBlockRenderer. Non-selected terrain quads are removed before entering the chunk mesh, selected ore faces bypass face culling and ambient occlusion, and the section visibility graph is kept open. Configure each ore family, raw ore blocks and fluid visibility in the module settings. Loaded chunk geometry is rebuilt when XRay or its filters change.

XRay works only with block states and chunks already received by the client. A server-side anti-XRay system may replace or hide ore states before the client receives them.

### Movement
- **NoFall:** changes the on-ground flag in outgoing movement packets while the local player is falling. This can prevent fall damage on permissive servers, including some anarchy servers. It is not guaranteed on every server: server-side movement validation or anti-cheat may reject the spoof, correct the player, or still apply damage.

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

`build/libs/prime-client-2.5.4.jar`

GitHub Actions also builds the project and uploads an artifact named `prime-client-26.3`.

## Install

1. Install Minecraft Java 26.3.
2. Install Fabric Loader for Minecraft 26.3.
3. Put a compatible Fabric API 26.3 jar in `.minecraft/mods`.
4. Copy `prime-client-2.5.4.jar` into `.minecraft/mods`.
5. Launch the Fabric 26.3 profile.
6. Press **Right Shift** to open PrimeClient.

## Offset disclaimer

PrimeClient uses Fabric and Minecraft's mapped public client APIs. It contains no guessed addresses, memory offsets, process injection or kernel components.

## License

MIT. See `LICENSE`.
