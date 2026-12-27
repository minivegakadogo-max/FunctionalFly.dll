#include "PrimeFlightBridge.h"

#include <cmath>
#include <mutex>

namespace {
std::mutex gMutex;
PrimeFlightHostApi gHost{};
bool gInitialized = false;
bool gFlightEnabled = false;

void logMessage(std::int32_t level, const char* message) {
    if (gHost.log) {
        gHost.log(gHost.context, level, message);
    }
}

bool playerReady() {
    return gHost.is_player_ready && gHost.is_player_ready(gHost.context) != 0;
}

bool flightPermitted() {
    return gHost.has_flight_permission &&
           gHost.has_flight_permission(gHost.context) != 0;
}

void restoreLocalState() {
    if (gHost.set_local_flight_prediction) {
        gHost.set_local_flight_prediction(gHost.context, 0);
    }
    if (gHost.restore_movement) {
        gHost.restore_movement(gHost.context);
    }
}

void stopBecausePermissionWasLost() {
    if (playerReady()) {
        (void)gHost.request_flight(gHost.context, 0);
    }
    restoreLocalState();
    gFlightEnabled = false;
    logMessage(
        PRIMEFLIGHT_LOG_WARNING,
        "Flight permission is no longer available; flight was disabled."
    );
}
} // namespace

std::uint32_t PRIMEFLIGHT_CALL PrimeFlight_GetAbiVersion() {
    return PRIMEFLIGHT_ABI_VERSION;
}

std::int32_t PRIMEFLIGHT_CALL PrimeFlight_Initialize(const PrimeFlightHostApi* host) {
    if (!host ||
        host->struct_size < sizeof(PrimeFlightHostApi) ||
        host->abi_version != PRIMEFLIGHT_ABI_VERSION ||
        !host->is_player_ready ||
        !host->has_flight_permission ||
        !host->request_flight ||
        !host->set_local_flight_prediction ||
        !host->restore_movement) {
        return PRIMEFLIGHT_INVALID_ARGUMENT;
    }

    std::lock_guard<std::mutex> lock(gMutex);
    if (gFlightEnabled && gInitialized) {
        restoreLocalState();
    }

    gHost = *host;
    gInitialized = true;
    gFlightEnabled = false;
    logMessage(PRIMEFLIGHT_LOG_INFO, "PrimeFlightBridge initialized.");
    return PRIMEFLIGHT_OK;
}

std::int32_t PRIMEFLIGHT_CALL PrimeFlight_SetEnabled(std::int32_t enabled) {
    std::lock_guard<std::mutex> lock(gMutex);

    if (!gInitialized) {
        return PRIMEFLIGHT_NOT_INITIALIZED;
    }

    if (enabled != 0) {
        if (gFlightEnabled) {
            return PRIMEFLIGHT_OK;
        }
        if (!playerReady()) {
            return PRIMEFLIGHT_PLAYER_NOT_READY;
        }
        if (!flightPermitted()) {
            logMessage(
                PRIMEFLIGHT_LOG_WARNING,
                "Flight was not enabled because the simulator has not granted permission."
            );
            return PRIMEFLIGHT_PERMISSION_DENIED;
        }
        if (gHost.request_flight(gHost.context, 1) == 0) {
            logMessage(PRIMEFLIGHT_LOG_WARNING, "The simulator rejected the flight request.");
            return PRIMEFLIGHT_HOST_REJECTED;
        }

        gHost.set_local_flight_prediction(gHost.context, 1);
        gFlightEnabled = true;
        logMessage(PRIMEFLIGHT_LOG_INFO, "Flight enabled.");
        return PRIMEFLIGHT_OK;
    }

    if (gFlightEnabled) {
        if (playerReady()) {
            (void)gHost.request_flight(gHost.context, 0);
        }
        restoreLocalState();
        gFlightEnabled = false;
        logMessage(PRIMEFLIGHT_LOG_INFO, "Flight disabled; movement state restored.");
    }

    return PRIMEFLIGHT_OK;
}

void PRIMEFLIGHT_CALL PrimeFlight_OnTick(float delta_seconds) {
    if (!std::isfinite(delta_seconds) || delta_seconds < 0.0f) {
        return;
    }

    std::lock_guard<std::mutex> lock(gMutex);
    if (!gInitialized || !gFlightEnabled) {
        return;
    }

    if (!playerReady()) {
        restoreLocalState();
        gFlightEnabled = false;
        logMessage(
            PRIMEFLIGHT_LOG_WARNING,
            "The local player is unavailable; flight was safely disabled."
        );
        return;
    }

    if (!flightPermitted()) {
        stopBecausePermissionWasLost();
    }
}

std::int32_t PRIMEFLIGHT_CALL PrimeFlight_IsEnabled() {
    std::lock_guard<std::mutex> lock(gMutex);
    return gInitialized && gFlightEnabled ? 1 : 0;
}

void PRIMEFLIGHT_CALL PrimeFlight_Shutdown() {
    std::lock_guard<std::mutex> lock(gMutex);
    if (gInitialized && gFlightEnabled) {
        if (playerReady()) {
            (void)gHost.request_flight(gHost.context, 0);
        }
        restoreLocalState();
    }
    gFlightEnabled = false;
    gInitialized = false;
    gHost = {};
}
