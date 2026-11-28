package com.giga.fly.mixin;

import com.giga.fly.FlyState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerFlightMixin {
    @Unique private boolean gigafly$snapshotTaken;
    @Unique private boolean gigafly$originalMayfly;
    @Unique private boolean gigafly$originalFlying;
    @Unique private float gigafly$originalFlyingSpeed;

    @Inject(method = "tick", at = @At("HEAD"))
    private void gigafly$applyFlight(CallbackInfo callbackInfo) {
        Player player = (Player) (Object) this;
        Abilities abilities = player.getAbilities();
        boolean eligible = !abilities.instabuild && !player.isSpectator();
        boolean updateServer = false;

        if (FlyState.enabled && eligible) {
            if (!gigafly$snapshotTaken) {
                gigafly$snapshotTaken = true;
                gigafly$originalMayfly = abilities.mayfly;
                gigafly$originalFlying = abilities.flying;
                gigafly$originalFlyingSpeed = abilities.getFlyingSpeed();
            }

            if (!abilities.mayfly) {
                abilities.mayfly = true;
                updateServer = true;
            }
            if (!abilities.flying) {
                abilities.flying = true;
                updateServer = true;
            }

            float targetSpeed = 0.05f * FlyState.speedMultiplier;
            if (Math.abs(abilities.getFlyingSpeed() - targetSpeed) > 0.0001f) {
                abilities.setFlyingSpeed(targetSpeed);
                updateServer = true;
            }
        } else if (gigafly$snapshotTaken) {
            if (abilities.mayfly != gigafly$originalMayfly) {
                abilities.mayfly = gigafly$originalMayfly;
                updateServer = true;
            }
            if (abilities.flying != gigafly$originalFlying) {
                abilities.flying = gigafly$originalFlying;
                updateServer = true;
            }
            if (Math.abs(abilities.getFlyingSpeed() - gigafly$originalFlyingSpeed) > 0.0001f) {
                abilities.setFlyingSpeed(gigafly$originalFlyingSpeed);
                updateServer = true;
            }
            gigafly$snapshotTaken = false;
        }

        if (updateServer && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.onUpdateAbilities();
        }
    }
}
