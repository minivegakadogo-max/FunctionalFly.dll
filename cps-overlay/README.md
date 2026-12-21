# CpsOverlay 26.71

Small Windows x64 HUD for Minecraft Bedrock launched through LeviLauncher. It displays left/right clicks per second and a keystrokes panel. The on-screen menu lets each module be enabled or disabled independently.

## Features

- **CPS Counter:** counts physical left and right mouse-button presses in a rolling one-second window.
- **Keystrokes:** shows W, A, S, D, Space and Shift while they are held.
- **Mod menu:** press Right Shift to open or close the overlay menu; click a row to toggle its module.
- **HUD controls:** F7 hides or shows the HUD; F8 moves it through four screen corners.
- Click-through HUD when the menu is closed; the menu accepts clicks without taking keyboard focus from Minecraft.

The code uses Win32 windowing and input-state APIs only. It does not read or write Minecraft memory, install game hooks, inspect network traffic, or depend on game offsets or LeviLamina headers.

## Compatibility

- Target package: Minecraft Bedrock 26.71, Windows x64.
- Loader: LeviLauncher's native `preload-native` loader.
- The DLL has no LeviLamina API dependency and is not an Android `.so` mod.
- The implementation is game-version-independent at the Win32 layer, but a successful build does not replace an in-game test on the exact launcher/game build.

## Prerequisites

For the GitHub Actions build, no local compiler is needed.

For a local build:

- Windows 10/11 x64.
- Visual Studio 2022 or Build Tools with **Desktop development with C++** and the MSVC x64 toolchain.

## Build

Run `build-local.bat` from a Developer Command Prompt or a normal Command Prompt with Visual Studio installed. The output folder is `build\CpsOverlay\`.

GitHub Actions also builds the DLL on Windows and publishes a `CpsOverlay-Bedrock-26.71` artifact containing `manifest.json` and `CpsOverlay.dll`.

## Install and use

1. Download the GitHub Actions artifact and extract it.
2. Import the package ZIP through LeviLauncher, or copy the extracted `CpsOverlay` folder into the `mods` folder of the intended Windows x64 instance.
3. Launch that instance and enter a world.
4. Press **Right Shift** to open the mod menu. Click **CPS Counter** or **Keystrokes** to toggle either feature.
5. Press **F7** to hide/show the HUD, and **F8** to change its corner.

The CPS count is based on physical mouse-button state while the Minecraft process is in the foreground. Keystrokes are sampled from Windows input state and are shown only while Minecraft is in the foreground.

## Offset disclaimer

No Minecraft addresses, signatures, or offsets are used. The DLL does not patch game code or depend on version-specific engine layouts.
