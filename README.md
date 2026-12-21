# Bedrock client builds

This repository contains two separate experiments:

- **PrimeXray / Fate build:** standalone `Nickel.Overlay.dll` pipeline for the Bedrock X-Ray menu. See [XRAY_BUILD.md](XRAY_BUILD.md).
- **FlyPremium:** native LeviLamina client mod for LeviLauncher. It is not a standalone Fate Injector DLL.

---

# FlyPremium 0.3.0 — toggleable flight attempt

Windows x64 LeviLamina client mod. It exposes a **Force Flight** switch through the [ModMenuBE](https://github.com/AFAlimru/ModMenuBE) config API and keeps **X** as a fallback keyboard toggle.

When enabled, FlyPremium captures the local player's original `MayFly` and `Flying` ability values, then reapplies both flags on every client-level tick. When disabled, it restores the captured values.

## Important version compatibility

- Build SDK pinned by this repository: LeviLamina client **26.60.14**, Windows x64.
- Minecraft Bedrock 26.71: **not validated and not claimed as supported**. A 26.60.14 DLL must not be treated as a verified 26.71 binary.
- Target: Windows x64 client through LeviLauncher.

## Build

GitHub Actions uses a Windows 2022 runner, Visual Studio C++ tools, LLVM 22 and XMake. Dependency compilation is limited to two parallel jobs to reduce peak memory use. Failed LeviLamina package-install logs are included in the diagnostic artifact.

On success, download the Actions artifact:

`FlyPremium-bedrock-26.60.14-win-x64`

It contains `FlyPremium.dll` and `manifest.json`. If compilation fails, it contains the available configure/build and package-install diagnostics instead.

## Install and use

1. Install a LeviLamina-enabled Bedrock client using LeviLauncher.
2. Install **ModMenuBE** as a separate LeviLamina mod to get the graphical configuration entry.
3. Import the FlyPremium mod folder through LeviLauncher, or place the folder containing `FlyPremium.dll` and `manifest.json` in the instance's `mods` directory.
4. Launch the matching client and enter a world.
5. Press **F8** to open ModMenuBE, select **FlyPremium**, open its configuration, and toggle **Force Flight**. Alternatively, press **X** in a loaded world.

If ModMenuBE is not installed, the X hotkey still works; the graphical settings entry will not be available.

## What the flight switch does — and does not do

The mod changes the local player's native `MayFly` and `Flying` ability flags and reapplies them on client ticks. This is a local client-side attempt. It does **not** forge movement packets, change server authority, or bypass anticheat. In multiplayer, the server can reject movement or overwrite abilities, which can cause rubberbanding. Server flight requires the server owner to grant the ability or install a server-side permission/mod.

## Build prerequisites for local compilation

- Windows 10/11 x64.
- Visual Studio 2022 or Build Tools with Desktop development with C++, MSVC x64 tools and Windows SDK.
- LLVM 22 with `clang-cl` on PATH.
- XMake 3.0.0 or newer.
- Git on PATH.

Run `build.bat` from a Windows Command Prompt.
