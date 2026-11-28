package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.BooleanSetting;
import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import com.ejemplo.atmospherebase.module.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives.Line;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    private volatile List<OreSpot> spots = List.of();
    private int lastScanTick = Integer.MIN_VALUE;
    private Object lastScannedLevel;

    public XRayModule() {
        super("XRay", "Outlines ores in nearby chunks already loaded by the client.", Category.VISUAL, false);
    }

    @Override
    public void onTick(Minecraft client) {
        if (client.player == null || client.level == null) {
            clearScanState();
            return;
        }

        if (lastScannedLevel != client.level) {
            spots = List.of();
            lastScannedLevel = client.level;
            lastScanTick = Integer.MIN_VALUE;
        }

        int currentTick = client.player.tickCount;
        if (lastScanTick != Integer.MIN_VALUE
                && currentTick >= lastScanTick
                && currentTick - lastScanTick < 20) {
            return;
        }
        lastScanTick = currentTick;

        BlockPos origin = client.player.blockPosition();
        int horizontal = radius.integer();
        int vertical = Math.min(24, Math.max(12, horizontal));
        int minY = Math.max(client.level.getMinY(), origin.getY() - vertical);
        int maxY = Math.min(client.level.getMaxY() - 1, origin.getY() + vertical);
        int perOreLimit = 256;

        List<OreSpot> found = new ArrayList<>();
        Map<String, Integer> counts = new HashMap<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int x = origin.getX() - horizontal; x <= origin.getX() + horizontal; x++) {
            for (int z = origin.getZ() - horizontal; z <= origin.getZ() + horizontal; z++) {
                cursor.set(x, origin.getY(), z);
                if (!client.level.hasChunkAt(cursor)) {
                    continue;
                }

                for (int y = minY; y <= maxY; y++) {
                    cursor.set(x, y, z);
                    Block block = client.level.getBlockState(cursor).getBlock();
                    Ore ore = oreOf(block);
                    if (ore == null || !isEnabled(ore.type())) {
                        continue;
                    }

                    int count = counts.getOrDefault(ore.type(), 0);
                    if (count >= perOreLimit) {
                        continue;
                    }

                    counts.put(ore.type(), count + 1);
                    found.add(new OreSpot(cursor.immutable(), ore.color(), ore.type()));
                }
            }
        }

        spots = List.copyOf(found);
    }

    public void appendLines(List<Line> lines) {
        if (!isEnabled()) {
            return;
        }

        for (OreSpot spot : spots) {
            ESPModule.appendBox(lines, new AABB(spot.position()), spot.color(), 2.0F);
        }
    }

    private void clearScanState() {
        spots = List.of();
        lastScanTick = Integer.MIN_VALUE;
        lastScannedLevel = null;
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
    protected void onEnable() {
        clearScanState();
    }

    @Override
    protected void onDisable() {
        clearScanState();
    }

    @Override
    public String suffix() {
        return radius.integer() + "m";
    }

    private record Ore(String type, int color) {
    }
}
