package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.BooleanSetting;
import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import com.ejemplo.atmospherebase.module.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives.Line;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class XRayModule extends Module {
    private record OreSpot(BlockPos position, int color, String type) {
    }

    private final NumberSetting radius = add(new NumberSetting("Radius", 24.0, 8.0, 48.0, 2.0));
    private final BooleanSetting diamond = add(new BooleanSetting("Diamond", true));
    private final BooleanSetting gold = add(new BooleanSetting("Gold", true));
    private final BooleanSetting iron = add(new BooleanSetting("Iron", true));
    private final BooleanSetting redstone = add(new BooleanSetting("Redstone", true));
    private final BooleanSetting lapis = add(new BooleanSetting("Lapis", true));
    private final BooleanSetting emerald = add(new BooleanSetting("Emerald", true));
    private final BooleanSetting coal = add(new BooleanSetting("Coal", false));
    private final BooleanSetting quartz = add(new BooleanSetting("Quartz", true));
    private final BooleanSetting ancientDebris = add(new BooleanSetting("Ancient Debris", true));
    private final List<OreSpot> spots = new CopyOnWriteArrayList<>();
    private int lastScanTick = Integer.MIN_VALUE;

    public XRayModule() {
        super("XRay", "Marks nearby loaded ore blocks through terrain with blue 3D outlines.", Category.VISUAL, false);
    }

    @Override
    public void onTick(Minecraft client) {
        if (client.player == null || client.level == null) {
            spots.clear();
            return;
        }

        if (client.player.tickCount - lastScanTick < 10) {
            return;
        }
        lastScanTick = client.player.tickCount;
        spots.clear();

        BlockPos origin = client.player.blockPosition();
        int horizontal = radius.integer();
        int vertical = Math.min(20, Math.max(8, horizontal / 2));
        int maxSpots = 300;

        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-horizontal, -vertical, -horizontal),
                origin.offset(horizontal, vertical, horizontal)
        )) {
            if (!client.level.hasChunkAt(pos)) {
                continue;
            }

            Block block = client.level.getBlockState(pos).getBlock();
            Ore ore = oreOf(block);
            if (ore == null || !isEnabled(ore.type())) {
                continue;
            }

            spots.add(new OreSpot(pos.immutable(), ore.color(), ore.type()));
            if (spots.size() >= maxSpots) {
                break;
            }
        }
    }

    public void appendLines(List<Line> lines) {
        if (!isEnabled()) {
            return;
        }
        for (OreSpot spot : spots) {
            ESPModule.appendBox(lines, new AABB(spot.position()), spot.color(), 1.7F);
        }
    }

    private boolean isEnabled(String type) {
        return switch (type) {
            case "diamond" -> diamond.isOn();
            case "gold" -> gold.isOn();
            case "iron" -> iron.isOn();
            case "redstone" -> redstone.isOn();
            case "lapis" -> lapis.isOn();
            case "emerald" -> emerald.isOn();
            case "coal" -> coal.isOn();
            case "quartz" -> quartz.isOn();
            case "ancient_debris" -> ancientDebris.isOn();
            default -> false;
        };
    }

    private static Ore oreOf(Block block) {
        String path = BuiltInRegistries.BLOCK.getKey(block).getPath();
        if (path.contains("diamond_ore")) return new Ore("diamond", 0xFF42E8FF);
        if (path.contains("gold_ore")) return new Ore("gold", 0xFFFFD34D);
        if (path.contains("iron_ore")) return new Ore("iron", 0xFFD8C6AE);
        if (path.contains("redstone_ore")) return new Ore("redstone", 0xFFFF5555);
        if (path.contains("lapis_ore")) return new Ore("lapis", 0xFF547CFF);
        if (path.contains("emerald_ore")) return new Ore("emerald", 0xFF53F58B);
        if (path.contains("coal_ore")) return new Ore("coal", 0xFFA8B1BE);
        if (path.equals("nether_quartz_ore")) return new Ore("quartz", 0xFFFFFFFF);
        if (path.equals("ancient_debris")) return new Ore("ancient_debris", 0xFFFF9A55);
        return null;
    }

    @Override
    protected void onDisable() {
        spots.clear();
        lastScanTick = Integer.MIN_VALUE;
    }

    @Override
    public String suffix() {
        return radius.integer() + "m";
    }

    private record Ore(String type, int color) {
    }
}
