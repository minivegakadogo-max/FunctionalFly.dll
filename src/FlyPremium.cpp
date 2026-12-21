#include <string_view>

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

class ForceFlyMod final {
public:
    static ForceFlyMod& instance() {
        static ForceFlyMod mod;
        return mod;
    }

    bool load() { return true; }

    bool enable() {
        auto mod = ll::mod::NativeMod::current();
        if (!mod) return false;

        auto& key = ll::input::KeyRegistry::getInstance().getOrCreateKey("force-fly-toggle", {'X'});
        if (!key.isValid()) {
            mod->getLogger().error("Could not register the X key binding.");
            return false;
        }

        key.registerButtonDownHandler([this](::FocusImpact, ::IClientInstance& client) {
            toggleFlight(client);
        });

        auto& events = ll::event::EventBus::getInstance();
        events.emplaceListener<ll::event::ClientJoinLevelEvent>(
            [this](ll::event::ClientJoinLevelEvent& event) {
                restoreAndForgetPlayer();
                capturePlayer(static_cast<LocalPlayer*>(&event.player()));
                event.player().sendMessage("[ForceFly] World loaded. Press X to force flight.");
            }
        );
        events.emplaceListener<ll::event::ClientLevelTickEvent>(
            [this](ll::event::ClientLevelTickEvent&) {
                enforceFlight();
            }
        );
        events.emplaceListener<ll::event::ClientExitLevelEvent>(
            [this](ll::event::ClientExitLevelEvent&) {
                restoreAndForgetPlayer();
            }
        );

        mod->getLogger().info("ForceFly loaded. Press X to toggle survival flight.");
        return true;
    }

    bool disable() {
        restoreAndForgetPlayer();
        if (auto mod = ll::mod::NativeMod::current()) {
            mod->getLogger().info("ForceFly disabled; original abilities restored when available.");
        }
        return true;
    }

    bool unload() { return disable(); }

private:
    LocalPlayer* mPlayer = nullptr;
    bool mEnabled = false;
    bool mOriginalMayFly = false;
    bool mOriginalFlying = false;

    void capturePlayer(LocalPlayer* player) {
        if (!player) return;
        mPlayer = player;
        mOriginalMayFly = player->getAbilities().getBool(AbilitiesIndex::MayFly);
        mOriginalFlying = player->getAbilities().getBool(AbilitiesIndex::Flying);
        mEnabled = false;
    }

    void toggleFlight(::IClientInstance& client) {
        auto* player = client.getLocalPlayer();
        if (!player) {
            if (auto mod = ll::mod::NativeMod::current()) {
                mod->getLogger().warn("X ignored: local player is not ready.");
            }
            return;
        }

        if (player != mPlayer) {
            restoreAndForgetPlayer();
            capturePlayer(player);
        }

        if (!mEnabled) {
            mEnabled = true;
            enforceFlight();
            player->sendMessage("[ForceFly] Flight: ON");
            return;
        }

        restoreOriginalAbilities();
        player->sendMessage("[ForceFly] Flight: OFF");
    }

    void enforceFlight() {
        if (!mEnabled || !mPlayer) return;

        auto& abilities = mPlayer->getAbilities();
        if (!abilities.getBool(AbilitiesIndex::MayFly)) {
            mPlayer->setAbility(AbilitiesIndex::MayFly, true);
        }
        if (!abilities.getBool(AbilitiesIndex::Flying)) {
            mPlayer->setAbility(AbilitiesIndex::Flying, true);
        }
    }

    void restoreOriginalAbilities() {
        if (!mPlayer || !mEnabled) return;
        mPlayer->setAbility(AbilitiesIndex::Flying, mOriginalFlying);
        mPlayer->setAbility(AbilitiesIndex::MayFly, mOriginalMayFly);
        mEnabled = false;
    }

    void restoreAndForgetPlayer() {
        restoreOriginalAbilities();
        mPlayer = nullptr;
        mEnabled = false;
        mOriginalMayFly = false;
        mOriginalFlying = false;
    }
};

LL_REGISTER_MOD(ForceFlyMod, ForceFlyMod::instance());
