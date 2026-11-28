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

    private static final int COLUMNS_PER_TICK = 64;
    private static final int PER_ORE_LIMIT = 256;

    private final NumberSetting radius = add(new NumberSetting("Radius", 24.0, 8.0, 48.0, 2.0));
    private final BooleanSetting throughWalls = add(new BooleanSetting("Through Walls", true));
    private final BooleanSetting diamond = add(new BooleanSetting("Diamond", true));
    private final BooleanSetting gold = add(new BooleanSetting("Gold", true));
    private final BooleanSetting iron = add(new BooleanSetting("Iron", true));
    private final BooleanSetting copper = add(new BooleanSetting("Copper", true));
    private final BooleanSetting redstone = add(new BooleanSetting("Redstone", true));
    private final BooleanSetting lapis = add(new BooleanSetting("Lapis", true));
    private final BooleanSetting emerald = add(new BooleanSetting("Emerald", true));
    private final BooleanSetting coal = add(new BooleanSetting("Coal", false));
    private final BooleanSetting quartz = add(new BooleanSetting("Quartz", true));
    private final BooleanSetting ancientDebris = add(new BooleanSetting("Ancient Debris", true));

    private final List<OreSpot> scanBuffer = new ArrayList<>();
    private volatile List<OreSpot> spots = List.of();

    private Object scanLevel;
    private int scanCenterX;
    private int scanCenterZ;
    private int scanRadius = -1;
    private int scanMinY;
    private int scanMaxY;
    private int scanWidth;
    private int scanColumn;
    private int scanColumns;
    private int columnsSincePublish;

    public XRayModule() {
        super("XRay", "Scans full-height columns in loaded chunks and outlines discovered ores.", Category.VISUAL, false);
    }

    public boolean renderThroughWalls() {
        return throughWalls.isOn();
    }

    @Override
    public void onTick(Minecraft client) {
        if (client.player == null || client.level == null) {
            clearScanState();
            return;
        }

        BlockPos playerPosition = client.player.blockPosition();
        int requestedRadius = radius.integer();
        boolean newWorld = scanLevel != client.level;
        boolean noScan = scanRadius < 0;
        long dx = (long) playerPosition.getX() - scanCenterX;
        long dz = (long) playerPosition.getZ() - scanCenterZ;
        long recenterDistance = (long) requestedRadius * requestedRadius;

        if (newWorld || noScan || requestedRadius != scanRadius || dx * dx + dz * dz > recenterDistance) {
            beginScan(client, playerPosition, requestedRadius);
        }

        int processed = 0;
        while (processed < COLUMNS_PER_TICK && scanColumn < scanColumns) {
            scanColumn(scanColumn++);
            processed++;
            columnsSincePublish++;
        }

        if (columnsSincePublish >= 8 || scanColumn >= scanColumns) {
            spots = List.copyOf(scanBuffer);
            columnsSincePublish = 0;
        }
    }

    private void beginScan(Minecraft client, BlockPos playerPosition, int requestedRadius) {
        scanLevel = client.level;
        scanCenterX = playerPosition.getX();
        scanCenterZ = playerPosition.getZ();
        scanRadius = requestedRadius;
        scanMinY = client.level.getMinY();
        scanMaxY = client.level.getMaxY();
        scanWidth = requestedRadius * 2 + 1;
        scanColumns = scanWidth * scanWidth;
        scanColumn = 0;
        columnsSincePublish = 0;
        scanBuffer.clear();
        spots = List.of();
    }

    private void scanColumn(int columnIndex) {
        int x = scanCenterX - scanRadius + columnIndex % scanWidth;
        int z = scanCenterZ - scanRadius + columnIndex / scanWidth;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        cursor.set(x, Math.max(scanMinY, Math.min(scanMaxY - 1, scanMinY)), z);
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || !client.level.hasChunkAt(cursor)) {
            return;
        }

        Map<String, Integer> counts = countTypesInBuffer();
        for (int y = scanMinY; y < scanMaxY; y++) {
            cursor.set(x, y, z);
            Block block = client.level.getBlockState(cursor).getBlock();
            Ore ore = oreOf(block);
            if (ore == null || counts.getOrDefault(ore.type(), 0) >= PER_ORE_LIMIT) {
                continue;
            }

            counts.merge(ore.type(), 1, Integer::sum);
            scanBuffer.add(new OreSpot(cursor.immutable(), ore.color(), ore.type()));
        }
    }

    private Map<String, Integer> countTypesInBuffer() {
        Map<String, Integer> counts = new HashMap<>();
        for (OreSpot spot : scanBuffer) {
            counts.merge(spot.type(), 1, Integer::sum);
        }
        return counts;
    }

    public void appendLines(Minecraft client, List<Line> lines) {
        if (!isEnabled() || client.player == null || client.level == null) {
            return;
        }

        for (OreSpot spot : spots) {
            if (!isEnabled(spot.type())) {
                continue;
            }
            ESPModule.appendBox(lines, new AABB(spot.position()), spot.color(), 2.0F);
        }
    }

    private void clearScanState() {
        scanBuffer.clear();
        spots = List.of();
        scanLevel = null;
        scanRadius = -1;
        scanColumn = 0;
        scanColumns = 0;
        columnsSincePublish = 0;
    }

    private boolean isEnabled(String type) {
        return switch (type) {
            case "diamond" -> diamond.isOn();
            case "gold" -> gold.isOn();
            case "iron" -> iron.isOn();
            case "copper" -> copper.isOn();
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
        if (path.contains("copper_ore")) return new Ore("copper", 0xFFFF965C);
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
