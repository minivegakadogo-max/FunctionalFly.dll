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
#include "mc/world/actor/player/Player.h"

class SurvivalFlyMod final {
public:
    static SurvivalFlyMod& instance() {
        static SurvivalFlyMod mod;
        return mod;
    }

    bool load() {
        return true;
    }

    bool enable() {
        auto mod = ll::mod::NativeMod::current();
        if (!mod) return false;

        auto& key = ll::input::KeyRegistry::getInstance().getOrCreateKey("survival-fly-toggle", {'X'});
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
                beginTracking(event.player());
                event.player().sendMessage("[SurvivalFly] World loaded. Press X to force flight.");
            }
        );

        events.emplaceListener<ll::event::ClientExitLevelEvent>(
            [this](ll::event::ClientExitLevelEvent&) {
                restoreAndClear();
            }
        );

        events.emplaceListener<ll::event::ClientLevelTickEvent>(
            [this](ll::event::ClientLevelTickEvent&) {
                enforceFlight();
            }
        );

        mod->getLogger().info("SurvivalFly loaded. Press X to toggle forced flight.");
        return true;
    }

    bool disable() {
        restoreAndClear();
        if (auto mod = ll::mod::NativeMod::current()) {
            mod->getLogger().info("SurvivalFly disabled; original flight abilities restored.");
        }
        return true;
    }

    bool unload() {
        return disable();
    }

private:
    Player* mPlayer = nullptr;
    bool mEnabled = false;
    bool mHasSnapshot = false;
    bool mOriginalMayFly = false;
    bool mOriginalFlying = false;

    void beginTracking(Player& player) {
        if (mPlayer == &player && mHasSnapshot) return;

        if (mPlayer != nullptr && mEnabled && mHasSnapshot) {
            mPlayer->setAbility(AbilitiesIndex::Flying, mOriginalFlying);
            mPlayer->setAbility(AbilitiesIndex::MayFly, mOriginalMayFly);
        }

        mPlayer = &player;
        mOriginalMayFly = player.getAbilities().getBool(AbilitiesIndex::MayFly);
        mOriginalFlying = player.getAbilities().getBool(AbilitiesIndex::Flying);
        mHasSnapshot = true;

        if (mEnabled) enforceFlight();
    }

    void toggleFlight(::IClientInstance& client) {
        auto* player = client.getLocalPlayer();
        if (player == nullptr) {
            if (auto mod = ll::mod::NativeMod::current()) {
                mod->getLogger().warn("X ignored: local player is not ready.");
            }
            return;
        }

        beginTracking(*player);

        if (!mEnabled) {
            mEnabled = true;
            enforceFlight();
            player->sendMessage("[SurvivalFly] Forced flight: ON");
            return;
        }

        restoreAbilities();
        mEnabled = false;
        player->sendMessage("[SurvivalFly] Forced flight: OFF");
    }

    void enforceFlight() {
        if (!mEnabled || mPlayer == nullptr) return;

        mPlayer->setAbility(AbilitiesIndex::MayFly, true);
        mPlayer->setAbility(AbilitiesIndex::Flying, true);
    }

    void restoreAbilities() {
        if (mPlayer == nullptr || !mHasSnapshot) return;

        mPlayer->setAbility(AbilitiesIndex::Flying, mOriginalFlying);
        mPlayer->setAbility(AbilitiesIndex::MayFly, mOriginalMayFly);
    }

    void restoreAndClear() {
        restoreAbilities();
        mPlayer = nullptr;
        mEnabled = false;
        mHasSnapshot = false;
        mOriginalMayFly = false;
        mOriginalFlying = false;
    }
};

LL_REGISTER_MOD(SurvivalFlyMod, SurvivalFlyMod::instance());
