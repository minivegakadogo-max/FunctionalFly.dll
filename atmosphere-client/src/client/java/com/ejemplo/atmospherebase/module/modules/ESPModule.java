package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.BooleanSetting;
import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import com.ejemplo.atmospherebase.module.NumberSetting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives.Line;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

import java.util.List;

public final class ESPModule extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 64.0, 8.0, 128.0, 4.0));
    private final BooleanSetting players = add(new BooleanSetting("Players", true));
    private final BooleanSetting mobs = add(new BooleanSetting("Mobs", true));
    private final BooleanSetting invisible = add(new BooleanSetting("Invisible", false));
    private final BooleanSetting throughWalls = add(new BooleanSetting("Through Walls", true));

    public ESPModule() {
        super("ESP", "Renders 3D entity boxes with an optional no-depth pass.", Category.VISUAL, false);
    }

    public boolean renderThroughWalls() {
        return throughWalls.isOn();
    }

    public void appendLines(Minecraft client, List<Line> lines) {
        if (!isEnabled() || client.player == null || client.level == null) {
            return;
        }

        for (Entity entity : client.level.entitiesForRendering()) {
            if (!isTarget(client, entity)) {
                continue;
            }

            appendBox(lines, entity.getBoundingBox(), colorFor(entity), 2.0F);
        }
    }

    public void submitThroughWalls(
            Minecraft client,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            RenderType renderType
    ) {
        if (!isEnabled() || !throughWalls.isOn() || client.player == null || client.level == null) {
            return;
        }

        for (Entity entity : client.level.entitiesForRendering()) {
            if (!isTarget(client, entity)) {
                continue;
            }

            collector.submitShapeOutline(
                    poseStack,
                    Shapes.create(entity.getBoundingBox()),
                    renderType,
                    colorFor(entity),
                    2.0F,
                    true
            );
        }
    }

    private boolean isTarget(Minecraft client, Entity entity) {
        if (!(entity instanceof LivingEntity living) || living == client.player || !living.isAlive()) {
            return false;
        }

        boolean isPlayer = entity instanceof Player;
        if ((isPlayer && !players.isOn()) || (!isPlayer && !mobs.isOn())) {
            return false;
        }
        if (!invisible.isOn() && entity.isInvisible()) {
            return false;
        }
        return client.player.distanceTo(entity) <= range.number();
    }

    private static int colorFor(Entity entity) {
        return entity instanceof Player ? 0xFF36B7FF : 0xFFFFB65C;
    }

    public static void appendBox(List<Line> out, AABB box, int color, float thickness) {
        double x0 = box.minX;
        double y0 = box.minY;
        double z0 = box.minZ;
        double x1 = box.maxX;
        double y1 = box.maxY;
        double z1 = box.maxZ;

        Vec3 b000 = new Vec3(x0, y0, z0);
        Vec3 b001 = new Vec3(x0, y0, z1);
        Vec3 b010 = new Vec3(x0, y1, z0);
        Vec3 b011 = new Vec3(x0, y1, z1);
        Vec3 b100 = new Vec3(x1, y0, z0);
        Vec3 b101 = new Vec3(x1, y0, z1);
        Vec3 b110 = new Vec3(x1, y1, z0);
        Vec3 b111 = new Vec3(x1, y1, z1);

        edge(out, b000, b001, color, thickness);
        edge(out, b001, b101, color, thickness);
        edge(out, b101, b100, color, thickness);
        edge(out, b100, b000, color, thickness);
        edge(out, b010, b011, color, thickness);
        edge(out, b011, b111, color, thickness);
        edge(out, b111, b110, color, thickness);
        edge(out, b110, b010, color, thickness);
        edge(out, b000, b010, color, thickness);
        edge(out, b001, b011, color, thickness);
        edge(out, b100, b110, color, thickness);
        edge(out, b101, b111, color, thickness);
    }

    private static void edge(List<Line> out, Vec3 start, Vec3 end, int color, float thickness) {
        out.add(new Line(start, end, color, thickness));
    }

    @Override
    public String suffix() {
        return range.integer() + "m";
    }
}
