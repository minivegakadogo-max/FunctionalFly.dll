package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;

public final class XRayModule extends Module {
    private static volatile boolean active;

    public XRayModule() {
        super(
                "XRay",
                "Hides non-ore block and fluid geometry while keeping ore block textures visible.",
                Category.VISUAL,
                false
        );
    }

    public static boolean isXrayActive() {
        return active;
    }

    public static boolean isOreBlock(BlockState state) {
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return path.endsWith("_ore") || path.equals("ancient_debris");
    }

    private static void rebuildChunkGeometry() {
        Minecraft client = Minecraft.getInstance();
        if (client.level != null) {
            client.levelExtractor.allChanged();
        }
    }

    @Override
    protected void onEnable() {
        active = true;
        rebuildChunkGeometry();
    }

    @Override
    protected void onDisable() {
        active = false;
        rebuildChunkGeometry();
    }

    @Override
    public String suffix() {
        return "ORES";
    }
}
