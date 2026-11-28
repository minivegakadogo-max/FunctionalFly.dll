package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

import java.util.IdentityHashMap;
import java.util.Map;

public final class ESPModule extends Module {
    private final Map<Player, Boolean> originalGlow = new IdentityHashMap<>();

    public ESPModule() {
        super("ESP", "Highlights other players with the vanilla glowing outline.", Category.VISUAL, false);
    }

    @Override
    public void onTick(Minecraft client) {
        if (client.player == null || client.level == null) {
            return;
        }

        for (Player target : client.level.players()) {
            if (target == client.player) {
                continue;
            }

            originalGlow.putIfAbsent(target, target.hasGlowingTag());
            target.setGlowingTag(true);
        }
    }

    @Override
    protected void onDisable() {
        for (Map.Entry<Player, Boolean> entry : originalGlow.entrySet()) {
            entry.getKey().setGlowingTag(entry.getValue());
        }
        originalGlow.clear();
    }
}
