package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import net.minecraft.client.Minecraft;

public final class ZoomModule extends Module {
    private Double previousFov;

    public ZoomModule() {
        super("Zoom", "Narrows the local field of view while enabled.", Category.VISUAL, false);
    }

    @Override
    protected void onEnable() {
        previousFov = OptionAccess.read(Minecraft.getInstance(), "fov");
    }

    @Override
    public void onTick(Minecraft client) {
        OptionAccess.write(client, "fov", 32.0);
    }

    @Override
    protected void onDisable() {
        if (previousFov != null) OptionAccess.write(Minecraft.getInstance(), "fov", previousFov);
    }
}
