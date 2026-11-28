package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.BooleanSetting;
import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import com.ejemplo.atmospherebase.module.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.Vec3;

public final class KillAuraModule extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 3.3, 2.5, 15.0, 0.1));
    private final NumberSetting aps = add(new NumberSetting("APS", 8.0, 1.0, 15.0, 0.5));
    private final NumberSetting minCharge = add(new NumberSetting("Min Charge", 0.90, 0.50, 1.0, 0.05));
    private final BooleanSetting players = add(new BooleanSetting("Players", true));
    private final BooleanSetting mobs = add(new BooleanSetting("Mobs", false));
    private final BooleanSetting rotate = add(new BooleanSetting("Rotate", true));
    private final BooleanSetting lineOfSight = add(new BooleanSetting("Line Of Sight", true));
    private long lastAttackMillis;

    public KillAuraModule() {
        super("KillAura", "Selects configured living targets up to 15 blocks away; servers still enforce their own attack reach.", Category.COMBAT, false);
    }

    @Override
    public void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null
                || client.gui.screen() != null || client.player.isUsingItem()) {
            return;
        }

        LivingEntity target = findTarget(client);
        if (target == null) {
            return;
        }

        if (rotate.isOn()) {
            face(client, target);
        }

        long now = System.currentTimeMillis();
        long interval = Math.max(1L, Math.round(1000.0 / aps.number()));
        if (now - lastAttackMillis < interval) {
            return;
        }

        if (client.player.getAttackStrengthScale(0.5F) < minCharge.number()) {
            return;
        }

        client.gameMode.attack(client.player, target);
        client.player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
        lastAttackMillis = now;
    }

    private LivingEntity findTarget(Minecraft client) {
        LivingEntity bestTarget = null;
        double bestDistance = range.number() * range.number();

        for (Entity entity : client.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity target) || target == client.player || !target.isAlive()) {
                continue;
            }

            if (entity instanceof Player player) {
                if (!players.isOn() || player.isSpectator()) {
                    continue;
                }
            } else if (!mobs.isOn()) {
                continue;
            }

            double distance = client.player.distanceToSqr(target);
            if (distance > bestDistance) {
                continue;
            }
            if (lineOfSight.isOn() && !client.player.hasLineOfSight(target)) {
                continue;
            }

            bestDistance = distance;
            bestTarget = target;
        }

        return bestTarget;
    }

    private static void face(Minecraft client, Entity target) {
        Vec3 eye = client.player.getEyePosition();
        Vec3 center = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
        Vec3 delta = center.subtract(eye);
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float yaw = (float) Math.toDegrees(Math.atan2(-delta.x, delta.z));
        float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, horizontal));
        client.player.setYRot(yaw);
        client.player.setXRot(Math.max(-90.0F, Math.min(90.0F, pitch)));
    }

    @Override
    public String suffix() {
        return String.format(java.util.Locale.ROOT, "%.1f m", range.number());
    }
}
