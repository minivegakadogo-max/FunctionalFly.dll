# Build status — SurvivalFly

- Build target: Windows x64, LeviLamina client API 26.60.
- Mod entry: `SurvivalFly.dll`.
- Manifest type: `native` (loaded by LeviLamina).
- Toggle: `X`.
- Ability behavior: reapplies `MayFly` and `Flying` during client level ticks while enabled.
- Restore: restores captured local ability values when toggled off, leaving the level, or disabling the mod.
- Workflow: `.github/workflows/build.yml`.
- Expected artifact: `SurvivalFly-bedrock-26.60-win-x64`.

This branch is not a Bedrock 26.71 build. Wait for a matching upstream LeviLamina client release before claiming 26.71 compatibility.
