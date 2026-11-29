package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.BooleanSetting;
import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import com.ejemplo.atmospherebase.module.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public final class ESPModule extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 64.0, 8.0, 128.0, 4.0));
    private final BooleanSetting players = add(new BooleanSetting("Players", true));
    private final BooleanSetting mobs = add(new BooleanSetting("Mobs", true));
    private final BooleanSetting invisible = add(new BooleanSetting("Invisible", false));

    private final Map<Entity, Boolean> originalGlow = new IdentityHashMap<>();

    public ESPModule() {
        super("ESP", "Uses Minecraft's native entity glow outline for stable through-wall ESP.", Category.VISUAL, false);
    }

    @Override
    public void onTick(Minecraft client) {
        if (client.player == null || client.level == null) {
            restoreGlow();
            return;
        }

        Set<Entity> glowingThisTick = Collections.newSetFromMap(new IdentityHashMap<>());

        for (Entity entity : client.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living) || living == client.player || !living.isAlive()) {
                continue;
            }

            boolean isPlayer = entity instanceof Player;
            if ((isPlayer && !players.isOn()) || (!isPlayer && !mobs.isOn())) {
                continue;
            }
            if (!invisible.isOn() && entity.isInvisible()) {
                continue;
            }
            if (client.player.distanceTo(entity) > range.number()) {
                continue;
            }

            boolean wasGlowing = originalGlow.computeIfAbsent(entity, Entity::isCurrentlyGlowing);
            if (!wasGlowing) {
                entity.setGlowingTag(true);
            }
            glowingThisTick.add(entity);
        }

        Iterator<Map.Entry<Entity, Boolean>> tracked = originalGlow.entrySet().iterator();
        while (tracked.hasNext()) {
            Map.Entry<Entity, Boolean> entry = tracked.next();
            if (!glowingThisTick.contains(entry.getKey())) {
                if (!entry.getValue()) {
                    entry.getKey().setGlowingTag(false);
                }
                tracked.remove();
            }
        }
    }

    private void restoreGlow() {
        for (Map.Entry<Entity, Boolean> entry : originalGlow.entrySet()) {
            if (!entry.getValue()) {
                entry.getKey().setGlowingTag(false);
            }
        }
        originalGlow.clear();
    }

    @Override
    protected void onDisable() {
        restoreGlow();
    }

    @Override
    public String suffix() {
        return range.integer() + "m";
    }
}
