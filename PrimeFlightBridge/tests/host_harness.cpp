#include "PrimeFlightBridge.h"

#include <Windows.h>

#include <cassert>
#include <cstdint>
#include <iostream>

struct FakeSimulator {
    bool ready = true;
    bool permission = true;
    bool accept_requests = true;
    bool server_flight = false;
    bool local_prediction = false;
    int request_count = 0;
    int restore_count = 0;
};

static std::int32_t PRIMEFLIGHT_CALL isReady(void* context) {
    return static_cast<FakeSimulator*>(context)->ready ? 1 : 0;
}

static std::int32_t PRIMEFLIGHT_CALL hasPermission(void* context) {
    return static_cast<FakeSimulator*>(context)->permission ? 1 : 0;
}

static std::int32_t PRIMEFLIGHT_CALL requestFlight(void* context, std::int32_t enabled) {
    auto& sim = *static_cast<FakeSimulator*>(context);
    ++sim.request_count;
    if (!sim.accept_requests) return 0;
    sim.server_flight = enabled != 0;
    return 1;
}

static void PRIMEFLIGHT_CALL setPrediction(void* context, std::int32_t enabled) {
    static_cast<FakeSimulator*>(context)->local_prediction = enabled != 0;
}

static void PRIMEFLIGHT_CALL restoreMovement(void* context) {
    auto& sim = *static_cast<FakeSimulator*>(context);
    ++sim.restore_count;
}

static void PRIMEFLIGHT_CALL logMessage(void*, std::int32_t, const char*) {
}

template <typename T>
static T loadFunction(HMODULE module, const char* name) {
    auto* proc = GetProcAddress(module, name);
    assert(proc && "Required DLL export is missing");
    return reinterpret_cast<T>(proc);
}

int main(int argc, char** argv) {
    assert(argc == 2 && "Pass the DLL path as the only argument");
    HMODULE dll = LoadLibraryA(argv[1]);
    assert(dll && "Could not load PrimeFlightBridge.dll");

    using GetAbiFn = std::uint32_t (PRIMEFLIGHT_CALL*)();
    using InitializeFn = std::int32_t (PRIMEFLIGHT_CALL*)(const PrimeFlightHostApi*);
    using SetEnabledFn = std::int32_t (PRIMEFLIGHT_CALL*)(std::int32_t);
    using OnTickFn = void (PRIMEFLIGHT_CALL*)(float);
    using IsEnabledFn = std::int32_t (PRIMEFLIGHT_CALL*)();
    using ShutdownFn = void (PRIMEFLIGHT_CALL*)();

    const auto getAbi = loadFunction<GetAbiFn>(dll, "PrimeFlight_GetAbiVersion");
    const auto initialize = loadFunction<InitializeFn>(dll, "PrimeFlight_Initialize");
    const auto setEnabled = loadFunction<SetEnabledFn>(dll, "PrimeFlight_SetEnabled");
    const auto onTick = loadFunction<OnTickFn>(dll, "PrimeFlight_OnTick");
    const auto isEnabled = loadFunction<IsEnabledFn>(dll, "PrimeFlight_IsEnabled");
    const auto shutdown = loadFunction<ShutdownFn>(dll, "PrimeFlight_Shutdown");

    assert(getAbi() == PRIMEFLIGHT_ABI_VERSION);

    FakeSimulator sim{};
    PrimeFlightHostApi host{};
    host.struct_size = sizeof(host);
    host.abi_version = PRIMEFLIGHT_ABI_VERSION;
    host.context = &sim;
    host.is_player_ready = &isReady;
    host.has_flight_permission = &hasPermission;
    host.request_flight = &requestFlight;
    host.set_local_flight_prediction = &setPrediction;
    host.restore_movement = &restoreMovement;
    host.log = &logMessage;

    assert(initialize(&host) == PRIMEFLIGHT_OK);

    // Enable is permission-gated and requests server authorization exactly once.
    assert(setEnabled(1) == PRIMEFLIGHT_OK);
    assert(isEnabled() == 1);
    assert(sim.server_flight);
    assert(sim.local_prediction);
    assert(sim.request_count == 1);

    // Ticks do not spam duplicate flight requests.
    onTick(1.0f / 60.0f);
    onTick(1.0f / 60.0f);
    assert(sim.request_count == 1);

    // Disable stops flight and restores movement.
    assert(setEnabled(0) == PRIMEFLIGHT_OK);
    assert(isEnabled() == 0);
    assert(!sim.server_flight);
    assert(!sim.local_prediction);
    assert(sim.restore_count == 1);

    // Permission denial is reported without changing state.
    sim.permission = false;
    assert(setEnabled(1) == PRIMEFLIGHT_PERMISSION_DENIED);
    assert(isEnabled() == 0);

    // Permission revoked mid-flight stops the controller on the next tick.
    sim.permission = true;
    assert(setEnabled(1) == PRIMEFLIGHT_OK);
    sim.permission = false;
    onTick(1.0f / 60.0f);
    assert(isEnabled() == 0);
    assert(!sim.local_prediction);
    assert(!sim.server_flight);

    // Invalid timing data is ignored.
    onTick(-1.0f);
    shutdown();
    FreeLibrary(dll);

    std::cout << "PrimeFlightBridge tests passed.\n";
    return 0;
}
