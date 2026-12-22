#include <atomic>
#include <Windows.h>

#include "ll/api/event/EventBus.h"
#include "ll/api/event/client/ClientExitLevelEvent.h"
#include "ll/api/event/client/ClientJoinLevelEvent.h"
#include "ll/api/event/world/ClientLevelTickEvent.h"
#include "ll/api/input/KeyRegistry.h"
#include "ll/api/mod/NativeMod.h"
#include "ll/api/mod/RegisterHelper.h"
#include "mc/client/game/IClientInstance.h"
#include "mc/client/player/LocalPlayer.h"
#include "mc/world/actor/player/AbilitiesIndex.h"
#include "mc/world/actor/player/LayeredAbilities.h"
#include "modmenu/ModMenuApi.h"

namespace {
std::atomic_bool gForceFlight{false};
std::atomic_bool gMenuRegistered{false};

int menuGetFlight(void*) {
    return gForceFlight.load(std::memory_order_relaxed) ? 1 : 0;
}

void menuSetFlight(void*, int enabled) {
    gForceFlight.store(enabled != 0, std::memory_order_relaxed);
}

ModMenuApi const* getModMenuApi() {
    HMODULE module = GetModuleHandleW(L"ModMenuBE.dll");
    if (!module) return nullptr;

    auto getApi = reinterpret_cast<ModMenu_GetApiFn>(
        GetProcAddress(module, "ModMenu_GetApi")
    );
    return getApi ? getApi(1) : nullptr;
}

bool registerModMenuScreen() {
    if (gMenuRegistered.load(std::memory_order_acquire)) return true;

    auto const* api = getModMenuApi();
    if (!api || api->version < 1 || !api->beginScreen || !api->addBool) {
        return false;
    }

    if (!api->beginScreen("FlyPremium", "Fly Premium")) {
        return false;
    }

    const int added = api->addBool(
        "FlyPremium",
        "force-flight",
        "Force Flight",
        "Enables local flight only while the server grants MayFly; applies once to avoid fighting server corrections.",
        &menuGetFlight,
        &menuSetFlight,
        nullptr
    );

    if (!added) {
        if (api->unregister) api->unregister("FlyPremium");
        return false;
    }

    gMenuRegistered.store(true, std::memory_order_release);
    return true;
}

void unregisterModMenuScreen() {
    if (auto const* api = getModMenuApi(); api && api->unregister) {
        api->unregister("FlyPremium");
    }
    gMenuRegistered.store(false, std::memory_order_release);
}
} // namespace

class FlyPremiumMod final {
public:
    static FlyPremiumMod& instance() {
        static FlyPremiumMod mod;
        return mod;
    }

    bool load() {
        return true;
    }

    bool enable() {
        auto mod = ll::mod::NativeMod::current();
        if (!mod) return false;

        auto& key = ll::input::KeyRegistry::getInstance().getOrCreateKey("fly-toggle", {'X'});
        if (!key.isValid()) {
            mod->getLogger().error("Could not register the X key binding.");
            return false;
        }

        key.registerButtonDownHandler([this](::FocusImpact, ::IClientInstance& client) {
            mClient = &client;
            const bool next = !gForceFlight.load(std::memory_order_relaxed);
            gForceFlight.store(next, std::memory_order_relaxed);
            updateFlight(client);
        });

        auto& events = ll::event::EventBus::getInstance();

        events.emplaceListener<ll::event::ClientJoinLevelEvent>(
            [this](ll::event::ClientJoinLevelEvent& event) {
                resetTracking();
                mClient = &event.self();
                event.player().sendMessage(
                    "[Fly Premium] Loaded. Open ModMenuBE (F8) and enable Force Flight, or press X."
                );
            }
        );

        events.emplaceListener<ll::event::ClientExitLevelEvent>(
            [this](ll::event::ClientExitLevelEvent&) {
                gForceFlight.store(false, std::memory_order_relaxed);
                restoreOriginalAbilities();
                mClient = nullptr;
            }
        );

        events.emplaceListener<ll::event::ClientLevelTickEvent>(
            [this](ll::event::ClientLevelTickEvent&) {
                if (!gMenuRegistered.load(std::memory_order_acquire)) {
                    registerModMenuScreen();
                }

                if (mClient) {
                    updateFlight(*mClient);
                }
            }
        );

        registerModMenuScreen();
        mod->getLogger().info(
            "Fly Premium loaded. ModMenuBE config: Force Flight. Fallback toggle: X."
        );
        return true;
    }

    bool disable() {
        gForceFlight.store(false, std::memory_order_relaxed);
        restoreOriginalAbilities();
        unregisterModMenuScreen();

        if (auto mod = ll::mod::NativeMod::current()) {
            mod->getLogger().info("Fly Premium disabled; original local abilities restored when available.");
        }
        return true;
    }

    bool unload() {
        return disable();
    }

private:
    ::IClientInstance* mClient = nullptr;
    ::LocalPlayer* mTrackedPlayer = nullptr;
    bool mCapturedOriginal = false;
    bool mApplied = false;
    bool mOriginalFlying = false;

    void updateFlight(::IClientInstance& client) {
        auto* player = client.getLocalPlayer();
        if (!player) return;

        if (player != mTrackedPlayer) {
            // A respawn or world transition invalidates the previous player pointer.
            // Never dereference that old pointer; capture the new local player's state.
            mTrackedPlayer = player;
            mCapturedOriginal = false;
            mApplied = false;
        }

        if (gForceFlight.load(std::memory_order_relaxed)) {
            const bool serverAllowsFlight =
                player->getAbilities().getBool(AbilitiesIndex::MayFly);

            if (!mCapturedOriginal) {
                mOriginalFlying = player->getAbilities().getBool(AbilitiesIndex::Flying);

                if (!serverAllowsFlight) {
                    // Do not invent permission locally: the server would correct movement
                    // and repeatedly forcing MayFly can make rubberbanding worse.
                    gForceFlight.store(false, std::memory_order_relaxed);
                    player->sendMessage(
                        "[Fly Premium] Flight not enabled: this world/server has not granted MayFly."
                    );
                    return;
                }

                mCapturedOriginal = true;
            }

            if (!serverAllowsFlight) {
                // The server revoked flight while the toggle was active. Stop cleanly
                // instead of fighting authoritative ability updates every tick.
                gForceFlight.store(false, std::memory_order_relaxed);
                if (mApplied) {
                    player->setAbility(AbilitiesIndex::Flying, mOriginalFlying);
                }
                player->sendMessage(
                    "[Fly Premium] Server revoked flight permission; toggle disabled to avoid rubberbanding."
                );
                mApplied = false;
                mCapturedOriginal = false;
                return;
            }

            // Apply once only. The server remains authoritative and we do not resend
            // or overwrite ability state on every tick.
            if (!mApplied) {
                player->setAbility(AbilitiesIndex::Flying, true);
                player->sendMessage("[Fly Premium] Flight: ON (server permission detected)");
                mApplied = true;
            }
            return;
        }

        if (mApplied && mCapturedOriginal) {
            player->setAbility(AbilitiesIndex::Flying, mOriginalFlying);
            player->sendMessage("[Fly Premium] Flight: OFF");
            mApplied = false;
            mCapturedOriginal = false;
        }
    }

    void restoreOriginalAbilities() {
        if (mClient && mTrackedPlayer && mApplied && mCapturedOriginal) {
            auto* currentPlayer = mClient->getLocalPlayer();
            if (currentPlayer == mTrackedPlayer) {
                currentPlayer->setAbility(AbilitiesIndex::Flying, mOriginalFlying);
            }
        }
        resetTracking();
    }

    void resetTracking() {
        mTrackedPlayer = nullptr;
        mCapturedOriginal = false;
        mApplied = false;
        mOriginalFlying = false;
    }
};

LL_REGISTER_MOD(FlyPremiumMod, FlyPremiumMod::instance());
