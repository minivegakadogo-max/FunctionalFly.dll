# PrimeESP — Bedrock 26.71 ESP / X-Ray DLL

## Target and source

This project builds **`Nickel.Overlay.dll`** for Windows x64 from the official Nickel **v3.0.0** source, pinned to immutable commit:

`f5e45c4ecbbcee647273d42977199b6e1c32240b`

Source: https://github.com/Mitsuaaki/nickel-client/tree/f5e45c4ecbbcee647273d42977199b6e1c32240b

The upstream v3.0.0 release names Minecraft Bedrock **1.26.70.3 and 1.26.71.1** as reference builds. It reports passing 60 offline client tests and 60 launcher checks, while noting that the final combined build was not verified in a live world.

The source includes the **ESP** module under **Visuals**. Settings include style (3D, 2D, corners, glass or skeleton), colors, range, player-only filtering, bounding boxes and health bars. X-Ray is a separate Visuals module with configurable block identifiers.

## Build artifact

The GitHub Actions workflow is **Build PrimeESP DLL**. It uses a Windows runner to check source inputs, configure CMake, compile the overlay, run offline tests, verify the PE AMD64 architecture and upload **PrimeESP-Bedrock-DLL**.

1. Open this repository's **Actions** tab.
2. Select **Build PrimeESP DLL**.
3. Open the newest successful run and download **PrimeESP-Bedrock-DLL**.
4. Extract the ZIP. It contains `Nickel.Overlay.dll`, the upstream license/third-party notices and `BUILD-INFO.txt`.

A successful CI run proves compilation, offline tests and PE packaging. It does not prove that the DLL loads correctly in a live 26.71 game session or through a particular third-party injector.

## ESP menu

- Open the Nickel menu with **Right Shift**.
- Open **Visuals** and enable **ESP**.
- Choose the style, color, range and player-only options as appropriate.
- Use only in worlds or private sessions where you have permission to use client-side visual modifications.

X-Ray remains a separate module under **Visuals**.

## Fate Injector and LeviLamina

The upstream release distributes `Nickel.Overlay.dll` as the overlay component. Its documentation describes standalone DLL use with an injector, but this repository's CI does **not** test Fate Injector itself. Do not treat a successful build or an injector's “Injected” message as proof that all game hooks are working.

This artifact is **not a LeviLamina mod**. LeviLamina uses its own version-matched loader/API; the official supported-version table currently lists client 1.26.60.5 for LeviLamina 26.60.x and does not list 1.26.71.1. Do not mix LeviLamina 26.6x dependencies into this Nickel overlay build.

For the upstream documented Windows launch path, use the official Nickel launcher: https://github.com/Mitsuaaki/nickel-client/releases/tag/v3.0.0

## License

The upstream project is GPL-3.0. The artifact includes `LICENSE` and `THIRD_PARTY_NOTICES.md`.
