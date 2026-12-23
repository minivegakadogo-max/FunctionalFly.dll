# PrimeESP — Bedrock ESP and X-Ray DLL

## What this build produces

The GitHub Actions workflow builds **`Nickel.Overlay.dll`**, a Windows x64 overlay from the pinned GPL-3.0 Nickel source:

`c25bfe3c6b4ef389f0e23656b994cb68951f6c76`

Source: https://github.com/Mitsuaaki/nickel-client/tree/c25bfe3c6b4ef389f0e23656b994cb68951f6c76

The pinned source already contains an **ESP** module in the **Visuals** category. Its settings include entity/player filtering, range, style, colors, bounding boxes and health display. The menu also contains the X-Ray module, with its editable block list.

This is the upstream Nickel overlay, not a newly written ESP-only DLL. Other upstream modules are included in the menu too; the ESP module is off until enabled in the menu. The separate `FlyPremium.cpp` source is not part of this artifact.

## Build artifact

1. Open this repository's **Actions** tab.
2. Select **Build PrimeESP DLL**.
3. Open the newest successful run and download **PrimeESP-Bedrock-DLL**.
4. Extract the ZIP. It contains `Nickel.Overlay.dll`, the upstream license/third-party notices and `BUILD-INFO.txt`.

The workflow compiles the overlay with the Windows x64 Visual Studio toolchain, runs the upstream offline tests, and checks that the result is an AMD64 PE DLL. CI does not launch Minecraft, so a successful build does not prove in-game compatibility with every Bedrock version or injector.

## In-game menu

- Open the Nickel menu with **Right Shift**.
- Open **Visuals** and enable **ESP**.
- Adjust its player-only filter, distance, style, colors, box and health options as desired.
- The **Xray** module remains available separately under **Visuals**.

## Compatibility notes

The source has explicit build profiles for Bedrock 1.26.62.1, 1.26.63.1 and 1.26.65.1, plus a signature-based resolver for later builds. A build that is not explicitly listed should be treated as unverified until tested locally. The resolver is designed to avoid installing game hooks when it cannot verify the required functions.

Fate Injector runtime behaviour is not verified by this build pipeline. Check the upstream project documentation for supported launch methods and version-specific notes.

## Source and license

- Upstream source: https://github.com/Mitsuaaki/nickel-client/tree/c25bfe3c6b4ef389f0e23656b994cb68951f6c76
- License: GNU GPL v3.0. The artifact includes `LICENSE` and `THIRD_PARTY_NOTICES.md`.
- Build source is pinned by immutable commit SHA in `.github/workflows/build-xray-fate.yml`.
