# SurvivalFly — Bedrock 26.60 API build

A client-side LeviLamina mod that toggles the local player's flight abilities and reapplies them on each client level tick while enabled.

## Features

- Press **X** to enable or disable forced flight.
- Sets `MayFly` and `Flying` to true while enabled.
- Reapplies both abilities on the client level tick.
- Captures the original values and restores them when disabled, when leaving a world, or when the mod is disabled.
- Uses LeviLamina's public client API; no hard-coded game offsets or direct memory patching.

## Compatibility

- Build target: Windows x64, LeviLamina 26.60 API.
- The package in this branch is **not certified for Minecraft Bedrock 26.71**.
- As of this build, the upstream LeviLamina release available to this project is 26.60.14. A new Bedrock hotfix does not automatically imply a compatible LeviLamina client build.
- A successful compile only verifies the selected toolchain and API. It does not prove that the DLL will load or work inside another Bedrock version.

## Multiplayer behavior

This changes the local player's client ability state. A remote server remains authoritative and may reject or overwrite the ability and movement state. This mod does not bypass server permissions, anti-cheat, or server-side validation. Use it in a local world or in a server where flight is permitted.

## Prerequisites

For GitHub Actions, no local compiler is needed.

For a local build:

- Windows 10/11 x64.
- Visual Studio 2022 or Build Tools with Desktop development with C++.
- XMake 3.0+.
- LLVM 22 with `clang-cl`.
- Git.

## Build

Run `build.bat` from a Developer Command Prompt or a normal Command Prompt with the required tools on PATH.

The output is staged under `dist/SurvivalFly/`. GitHub Actions uploads the same mod folder as an artifact named `SurvivalFly-bedrock-26.60-win-x64`.

## Install

1. Install a Bedrock version that is supported by the matching LeviLamina client build.
2. Enable LeviLamina in the LeviLauncher instance.
3. Import the build artifact ZIP or copy the `SurvivalFly` folder into that instance's `mods` directory.
4. Launch the matching game build, enter a world and press **X**.

## Offset disclaimer

The mod calls LeviLamina's `Player::setAbility` and ability accessors. It does not contain guessed addresses, signatures, or hard-coded offsets.
