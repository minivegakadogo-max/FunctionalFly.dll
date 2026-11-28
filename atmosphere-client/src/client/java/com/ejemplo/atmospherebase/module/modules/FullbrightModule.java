package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import net.minecraft.client.Minecraft;

public final class FullbrightModule extends Module {
    private Double previousGamma;

    public FullbrightModule() {
        super("Fullbright", "Raises the local gamma setting for clearer caves.", Category.VISUAL, false);
    }

    @Override
    protected void onEnable() {
        previousGamma = OptionAccess.read(Minecraft.getInstance(), "gamma");
    }

    @Override
    public void onTick(Minecraft client) {
        OptionAccess.write(client, "gamma", 16.0);
    }

    @Override
    protected void onDisable() {
        if (previousGamma != null) OptionAccess.write(Minecraft.getInstance(), "gamma", previousGamma);
    }
}
