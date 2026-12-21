# Build status — FlyPremium 0.3.0

- Branch: `flypremium-menu-26.60-sdk`
- Target SDK: LeviLamina 26.60.0 client, Windows x64.
- Features: ModMenuBE `Force Flight` checkbox, X hotkey fallback, per-client-tick reapplication of `MayFly` and `Flying`, restoration of captured local ability values when disabled.
- ModMenuBE integration: C API loaded dynamically; ModMenuBE is an optional separate mod.
- Bedrock 26.71: not verified. The current published LeviLamina SDK/release line checked for this build is 26.60.x.
- Workflow: `.github/workflows/build.yml`
- Expected artifact: `FlyPremium-bedrock-26.60-win-x64`

A DLL is available only after the Windows GitHub Actions workflow completes successfully and uploads the artifact. Compilation success does not establish multiplayer-server flight support.
