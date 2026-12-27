#pragma once

#include <cstdint>

#if defined(_WIN32)
#  define PRIMEFLIGHT_EXPORT extern "C" __declspec(dllexport)
#  define PRIMEFLIGHT_CALL __cdecl
#else
#  define PRIMEFLIGHT_EXPORT extern "C"
#  define PRIMEFLIGHT_CALL
#endif

inline constexpr std::uint32_t PRIMEFLIGHT_ABI_VERSION = 1;

enum PrimeFlightResult : std::int32_t {
    PRIMEFLIGHT_OK = 0,
    PRIMEFLIGHT_INVALID_ARGUMENT = 1,
    PRIMEFLIGHT_NOT_INITIALIZED = 2,
    PRIMEFLIGHT_PLAYER_NOT_READY = 3,
    PRIMEFLIGHT_PERMISSION_DENIED = 4,
    PRIMEFLIGHT_HOST_REJECTED = 5
};

enum PrimeFlightLogLevel : std::int32_t {
    PRIMEFLIGHT_LOG_INFO = 0,
    PRIMEFLIGHT_LOG_WARNING = 1,
    PRIMEFLIGHT_LOG_ERROR = 2
};

// Implement these callbacks inside your simulator.
// request_flight must use the simulator's normal, authenticated and validated
// gameplay path. It must not forge raw packets or bypass server-side checks.
// Callbacks are invoked synchronously on the caller's thread and must not
// re-enter PrimeFlightBridge.
struct PrimeFlightHostApi {
    std::uint32_t struct_size;
    std::uint32_t abi_version;
    void* context;

    std::int32_t (PRIMEFLIGHT_CALL* is_player_ready)(void* context);
    std::int32_t (PRIMEFLIGHT_CALL* has_flight_permission)(void* context);

    // Return non-zero only when the simulator accepted the request.
    std::int32_t (PRIMEFLIGHT_CALL* request_flight)(void* context, std::int32_t enabled);

    // Local prediction is optional; the server remains authoritative.
    void (PRIMEFLIGHT_CALL* set_local_flight_prediction)(void* context, std::int32_t enabled);

    // Restore gravity / movement integration when flight is disabled or revoked.
    void (PRIMEFLIGHT_CALL* restore_movement)(void* context);

    // Optional diagnostic callback.
    void (PRIMEFLIGHT_CALL* log)(
        void* context,
        std::int32_t level,
        const char* message
    );
};

PRIMEFLIGHT_EXPORT std::uint32_t PRIMEFLIGHT_CALL PrimeFlight_GetAbiVersion();
PRIMEFLIGHT_EXPORT std::int32_t PRIMEFLIGHT_CALL PrimeFlight_Initialize(
    const PrimeFlightHostApi* host
);
PRIMEFLIGHT_EXPORT std::int32_t PRIMEFLIGHT_CALL PrimeFlight_SetEnabled(
    std::int32_t enabled
);
PRIMEFLIGHT_EXPORT void PRIMEFLIGHT_CALL PrimeFlight_OnTick(float delta_seconds);
PRIMEFLIGHT_EXPORT std::int32_t PRIMEFLIGHT_CALL PrimeFlight_IsEnabled();
PRIMEFLIGHT_EXPORT void PRIMEFLIGHT_CALL PrimeFlight_Shutdown();
