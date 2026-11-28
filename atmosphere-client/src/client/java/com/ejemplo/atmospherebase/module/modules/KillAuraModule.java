package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public final class KillAuraModule extends Module {
    private int attackDelay;

    public KillAuraModule() {
        super("Kill Aura", "Automatically attacks nearby hostile entities and players.", Category.COMBAT, false);
    }

    @Override
    public void onTick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null || client.gameMode == null || !player.isAlive()) return;
        if (attackDelay > 0) {
            attackDelay--;
            return;
        }
        if (player.getAttackStrengthScale(0.0f) < 0.92f) return;

        AABB area = player.getBoundingBox().inflate(4.2);
        Entity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity entity : client.level.getEntities(player, area, candidate ->
            candidate instanceof LivingEntity living && living.isAlive()
                && !living.isSpectator()
                && (candidate instanceof Enemy || candidate instanceof Player))) {
            double distance = player.distanceToSqr(entity);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = entity;
            }
        }

        if (best instanceof LivingEntity target && bestDistance <= 4.2 * 4.2) {
            client.gameMode.attack(player, target);
            player.swing(InteractionHand.MAIN_HAND, player.getMainHandItem().getAttackAnimation(), false);
            attackDelay = 2;
        }
    }
}
