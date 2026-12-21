# ForceFly — Survival flight

A small LeviLamina client mod for Windows x64 Bedrock clients. Press **X** to request survival flight and keep the local player abilities enabled while the toggle is on.

## Features

- X toggles flight on and off.
- Captures the original `MayFly` and `Flying` values before enabling.
- Rechecks the local player on every `ClientLevelTickEvent`.
- Reapplies `MayFly=true` or `Flying=true` only when the current local value is false.
- Restores captured values when toggled off, leaving the world, or disabling the mod.

## Compatibility

- Built against LeviLamina 26.60.0 / Bedrock client 1.26.60.5.
- Windows x64 client.
- Not a Bedrock 26.71 build. The official LeviLamina compatibility list does not currently list a 26.71 client target.
- This module uses the documented LeviLamina `Player::setAbility` API. A remote server can reject or overwrite a client-side ability change. Reapplying local ability state does not guarantee survival flight on a server and does not prevent server movement corrections.

## Prerequisites

- Windows 10/11 x64.
- LeviLauncher with a Bedrock 1.26.60.5 client instance.
- LeviLamina 26.60.x installed for that instance.
- Visual Studio 2022 / Build Tools with Desktop development with C++.
- LLVM 22, XMake 3.0+, and Git for local builds.

## Build

Run `build.bat` from a Developer Command Prompt. The output is staged in `dist/ForceFly/`.

GitHub Actions builds the module on a Windows 2022 runner and uploads `ForceFly-bedrock-26.60.5-win-x64`.

## Install and use

1. Download the Actions artifact and extract it.
2. Install the folder as a LeviLamina mod in the matching Bedrock 1.26.60.5 LeviLauncher instance.
3. Launch Minecraft and enter a world.
4. Press **X** to enable the flight request. Press **X** again to restore the previous ability values.

## Offset disclaimer

No hard-coded offsets, signatures, or raw game-memory writes are used.
