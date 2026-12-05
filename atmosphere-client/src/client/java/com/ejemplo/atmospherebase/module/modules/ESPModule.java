package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.AtmosphereClient;
import com.ejemplo.atmospherebase.module.BooleanSetting;
import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import com.ejemplo.atmospherebase.module.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class ESPModule extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 64.0, 8.0, 128.0, 4.0));
    private final BooleanSetting players = add(new BooleanSetting("Players", true));
    private final BooleanSetting mobs = add(new BooleanSetting("Mobs", true));
    private final BooleanSetting invisible = add(new BooleanSetting("Invisible", false));

    public ESPModule() {
        super("ESP", "Forces vanilla entity outline rendering for selected nearby entities.", Category.VISUAL, false);
    }

    public static boolean shouldRenderOutline(Entity entity) {
        ESPModule module = getModule();
        if (module == null || !module.isEnabled()) {
            return false;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || entity == client.player
                || entity.level() != client.level || !(entity instanceof LivingEntity living) || !living.isAlive()) {
            return false;
        }

        boolean isPlayer = entity instanceof Player;
        if ((isPlayer && !module.players.isOn()) || (!isPlayer && !module.mobs.isOn())) {
            return false;
        }

        return client.player.distanceTo(entity) <= module.range.number();
    }

    public static boolean shouldRevealInvisible(Entity entity) {
        ESPModule module = getModule();
        return module != null && module.isEnabled() && module.invisible.isOn()
                && shouldRenderOutline(entity);
    }

    private static ESPModule getModule() {
        try {
            return AtmosphereClient.getInstance().moduleManager().getModule(ESPModule.class);
        } catch (IllegalStateException ignored) {
            return null;
        }
    }

    @Override
    public String suffix() {
        return range.integer() + "m";
    }
}
