package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import net.minecraft.client.Minecraft;

public final class AutoSprintModule extends Module {
    public AutoSprintModule() {
        super("Auto Sprint", "Automatically sprints while moving forward and not sneaking.", Category.MOVEMENT, false);
    }

    @Override
    public void onTick(Minecraft client) {
        if (client.player == null || client.options == null) {
            return;
        }

        if (client.options.keyUp.isDown() && !client.player.isShiftKeyDown()) {
            client.player.setSprinting(true);
        }
    }
}
