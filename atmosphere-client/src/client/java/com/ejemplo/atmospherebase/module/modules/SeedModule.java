package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;

public final class SeedModule extends Module {
    public SeedModule() {
        super("Seed", "Displays the world seed when an integrated single-player server exposes it.", Category.MISC, false);
    }

    public String getSeedLabel(Minecraft client) {
        MinecraftServer server = client.getSingleplayerServer();
        if (server == null) {
            return "Seed: unavailable on remote servers";
        }
        return "Seed: " + server.overworld().getSeed();
    }
}
