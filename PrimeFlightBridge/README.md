# PrimeFlightBridge — native Windows x64 DLL

A fresh C++20 DLL for integrating an explicit flight toggle into a simulator you own.

## What it provides

- Exported C ABI: initialize, enable/disable, tick, query state, shutdown.
- Permission-gated flight requests through callbacks supplied by the host simulator.
- Local movement prediction and restoration callbacks.
- Automatic stop if the player disappears or permission is revoked.
- No hard-coded Bedrock offsets, guessed vtables, process-memory writes, raw packet forgery, or injector dependency.
- A Windows test harness that loads the built DLL with `LoadLibrary` and exercises its exports.

## Host integration

Include `include/PrimeFlightBridge.h` in your simulator. Implement `PrimeFlightHostApi` callbacks against your own engine:

- `is_player_ready`: return non-zero when the local player is available.
- `has_flight_permission`: return non-zero only while the server/authority grants flight.
- `request_flight`: use the simulator's ordinary authenticated gameplay command or packet path and return non-zero only when accepted.
- `set_local_flight_prediction`: enable or disable client prediction.
- `restore_movement`: restore normal gravity and movement integration.
- `log`: optional logging.

The bridge is not a Bedrock ABI adapter and is not a Fate Injector payload. It cannot safely assume that a proprietary Bedrock binary has the same in-memory layout as your simulator. The host must provide the callbacks for the exact build it owns.

Callbacks run synchronously on the calling thread and must not re-enter this DLL. Call `PrimeFlight_OnTick(delta_seconds)` from the simulator's client tick. Call `PrimeFlight_SetEnabled(1)` to request flight and `PrimeFlight_SetEnabled(0)` to stop it.

## Build and tests

GitHub Actions uses Visual Studio 2022 / MSVC x64:

1. Build `PrimeFlightBridge.dll`.
2. Build the dynamic-loading test harness.
3. Load the DLL and test enable/disable, permission denial, permission revocation, tick behavior and cleanup.
4. Verify the PE machine type is AMD64.
5. Upload the DLL, test executable and header as an Actions artifact.

## Compatibility

This DLL has a stable, project-defined C ABI. It is not binary-compatible with LeviLamina or Bedrock internal classes until your simulator implements the host adapter above.
