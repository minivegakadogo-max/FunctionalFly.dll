# PrimeClient — Minecraft Java 26.3

PrimeClient is a blue-themed modular Fabric client with a Right Shift ClickGUI, configurable movement feel, combat testing module and HUD utilities.

## Modules

- Kill Aura — automated attacks on nearby living targets.
- Vector Drive — momentum-based flight with acceleration, glide, vertical lift and sprint boost. WASD steers, Space rises, Shift descends, Sprint boosts.
- Auto Sprint — sprint while moving forward.
- Fullbright — raises local gamma and restores the previous value when disabled.
- Zoom — narrows the FOV while enabled and restores the previous setting.
- Coordinates — XYZ HUD.
- ArrayList HUD — shows enabled modules.
- Session Stats — elapsed session timer.

## Requirements

- Minecraft Java Edition 26.3
- Fabric Loader 0.20.1 or newer
- Fabric API for 26.3
- Java 25

## Build

From this directory:

    gradle --no-daemon clean build

The compiled mod is written to:

    build/libs/primeclient-1.0.0.jar

## Usage

1. Install Fabric for Minecraft 26.3 and Java 25.
2. Put PrimeClient and the matching Fabric API jar in the Minecraft mods folder.
3. Launch the Fabric 26.3 profile.
4. Press Right Shift to open or close the ClickGUI.
5. Select a category and click a module card to toggle it.

Vector Drive is a momentum-based local movement module. Multiplayer servers control authoritative player movement and may reject client-side movement changes; this project does not attempt to conceal or bypass server-side checks.

## Project notes

The mod uses Minecraft unobfuscated names and Fabric client APIs. It does not contain hard-coded game offsets or injected native DLL code.
