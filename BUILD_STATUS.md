# Build status — FlyPremium 0.3.0

- Branch: `flypremium-menu-26.60-sdk`
- Target SDK: LeviLamina 26.60.14 client, Windows x64.
- Features: ModMenuBE `Force Flight` checkbox, X hotkey fallback, per-client-tick reapplication of `MayFly` and `Flying`, restoration of captured local ability values when disabled.
- ModMenuBE integration: C API loaded dynamically; ModMenuBE is an optional separate mod.
- Bedrock 26.71: not verified. Do not treat this build as compatible with 26.71.
- Workflow: `.github/workflows/build.yml`
- Expected artifact: `FlyPremium-bedrock-26.60.14-win-x64`
- Build diagnostics: the workflow uploads failed XMake package logs when available.

The previous workflow failed while compiling the LeviLamina dependency before the FlyPremium source was reached. The updated workflow uses the 26.60.14 package and two parallel jobs to lower peak build memory, and exports the package's own failure log.

A DLL is available only after the Windows GitHub Actions workflow completes successfully and uploads it. Compilation success does not establish multiplayer-server flight support.
