package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.BooleanSetting;
import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;

public final class XRayModule extends Module {
    private static volatile boolean active;
    private static volatile XRayModule instance;

    private final BooleanSetting diamonds = add(new BooleanSetting("Diamonds", true));
    private final BooleanSetting emeralds = add(new BooleanSetting("Emeralds", true));
    private final BooleanSetting gold = add(new BooleanSetting("Gold", true));
    private final BooleanSetting iron = add(new BooleanSetting("Iron", true));
    private final BooleanSetting copper = add(new BooleanSetting("Copper", true));
    private final BooleanSetting coal = add(new BooleanSetting("Coal", true));
    private final BooleanSetting redstone = add(new BooleanSetting("Redstone", true));
    private final BooleanSetting lapis = add(new BooleanSetting("Lapis", true));
    private final BooleanSetting quartz = add(new BooleanSetting("Quartz", true));
    private final BooleanSetting ancientDebris = add(new BooleanSetting("Ancient Debris", true));
    private final BooleanSetting rawBlocks = add(new BooleanSetting("Raw Ore Blocks", true));
    private final BooleanSetting showFluids = add(new BooleanSetting("Show Fluids", false));

    public XRayModule() {
        super(
                "XRay",
                "Hides non-selected terrain and keeps selected ore block textures visible.",
                Category.VISUAL,
                false
        );
        instance = this;
    }

    public static boolean isXrayActive() {
        return active;
    }

    public static boolean shouldHideFluids() {
        XRayModule module = instance;
        return active && module != null && !module.showFluids.isOn();
    }

    public static boolean isOreBlock(BlockState state) {
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        XRayModule module = instance;
        if (module == null) {
            return isKnownOrePath(path);
        }
        return module.isSelectedOre(path);
    }

    private boolean isSelectedOre(String path) {
        if (path.equals("ancient_debris")) {
            return ancientDebris.isOn();
        }
        if (path.startsWith("raw_") && path.endsWith("_block")) {
            return rawBlocks.isOn();
        }
        if (!path.endsWith("_ore")) {
            return false;
        }
        if (path.contains("diamond")) return diamonds.isOn();
        if (path.contains("emerald")) return emeralds.isOn();
        if (path.contains("gold")) return gold.isOn();
        if (path.contains("iron")) return iron.isOn();
        if (path.contains("copper")) return copper.isOn();
        if (path.contains("coal")) return coal.isOn();
        if (path.contains("redstone")) return redstone.isOn();
        if (path.contains("lapis")) return lapis.isOn();
        if (path.contains("quartz")) return quartz.isOn();
        return false;
    }

    private static boolean isKnownOrePath(String path) {
        return path.endsWith("_ore") || path.equals("ancient_debris")
                || (path.startsWith("raw_") && path.endsWith("_block"));
    }

    @Override
    public void onSettingsChanged() {
        if (isEnabled()) {
            rebuildChunkGeometry();
        }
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
        return "CUSTOM";
    }
}
