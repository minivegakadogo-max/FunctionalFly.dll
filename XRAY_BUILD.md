# PrimeXray — Bedrock X-Ray DLL

## What this build produces

The GitHub Actions workflow builds **`Nickel.Overlay.dll`**, an x64 Windows overlay containing the Nickel in-game menu and its X-Ray visual module. It is pinned to source commit:

`c25bfe3c6b4ef389f0e23656b994cb68951f6c76`  
Source: https://github.com/Mitsuaaki/nickel-client

The X-Ray module filters terrain rendering so that the configured ore blocks remain visible through other blocks. It has an enable/disable switch and an editable list of block identifiers. The default list contains the common overworld ores, deepslate variants, Nether gold and Nether quartz.

This is a build of the upstream GPL-3.0 client overlay, not a rewrite of the old `FlyPremium.cpp` flight mod. Other Nickel modules are present in the menu but are not automatically enabled by this build.

## Build artifact

1. Open this repository's **Actions** tab.
2. Select **Build PrimeXray DLL**.
3. Open the newest successful run and download the artifact named **PrimeXray-Bedrock-DLL**.
4. Extract the ZIP. It contains `Nickel.Overlay.dll`, the upstream license/third-party notices and `BUILD-INFO.txt`.

The workflow compiles the overlay with the Windows x64 Visual Studio toolchain and runs the upstream offline tests. A successful Actions run proves compilation and those offline tests only; it does not prove that the DLL works inside every Bedrock version or injector.

## In-game menu

- Load the DLL into the Windows Bedrock process.
- Press **Right Shift** to open or close the menu.
- Open **Visuals** and toggle **Xray**.
- Open the Xray settings to change the block list.

## Fate Injector

The overlay contains a Windows `DllMain` entry point that starts its initialization worker when loaded. That is compatible in design with a normal `LoadLibrary`-based DLL loader. Fate Injector plus Bedrock 26.66 has not been tested by this build pipeline, so a successful injection message alone is not proof that the menu or X-Ray hooks initialized. Check `overlay.log` beside the DLL for the build-detection result and renderer startup messages.

The upstream launcher is the documented fallback: download **Nickel.exe** from https://github.com/Mitsuaaki/nickel-client/releases/latest, start Minecraft, open Nickel.exe, click **Load**, then press Right Shift in a world.

## Bedrock version notes

As of 2026-12-06, the latest Bedrock release found for Windows is **26.66**. The pinned Nickel source has explicit build profiles for 1.26.62.1, 1.26.63.1 and 1.26.65.1. It also has a signature-based resolver for 1.26.60 and later. That resolver attempts to identify required functions in an unlisted build and refuses the game hooks when it cannot verify them. **26.66 is not an explicitly listed/hash-validated profile in this source snapshot.** Treat it as unverified until tested in the game.

## Source and license

- Upstream source: https://github.com/Mitsuaaki/nickel-client/tree/c25bfe3c6b4ef389f0e23656b994cb68951f6c76
- License: GNU GPL v3.0. The artifact includes the upstream `LICENSE` and `THIRD_PARTY_NOTICES.md`.
- Build source is pinned by immutable commit SHA in `.github/workflows/build-xray-fate.yml`.
