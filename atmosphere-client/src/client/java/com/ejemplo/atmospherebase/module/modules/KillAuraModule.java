package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public final class KillAuraModule extends Module {
    private int attackDelay;

    public KillAuraModule() {
        super("KillAura", "Automatically attacks the nearest visible player within vanilla melee reach.", Category.COMBAT, false);
    }

    @Override
    public void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null || client.gui.screen() != null) {
            return;
        }

        if (++attackDelay < 10) {
            return;
        }
        attackDelay = 0;

        if (client.player.getAttackStrengthScale(0.0F) < 0.92F) {
            return;
        }

        Player target = client.level.players().stream()
                .filter(player -> player != client.player)
                .filter(Player::isAlive)
                .filter(player -> !player.isSpectator())
                .filter(player -> !client.player.isAlliedTo(player))
                .filter(player -> client.player.distanceTo(player) <= 3.65F)
                .filter(client.player::hasLineOfSight)
                .min((left, right) -> Double.compare(
                        client.player.distanceToSqr(left),
                        client.player.distanceToSqr(right)
                ))
                .orElse(null);

        if (target != null) {
            client.gameMode.attack(client.player, target);
            client.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        }
    }
}
