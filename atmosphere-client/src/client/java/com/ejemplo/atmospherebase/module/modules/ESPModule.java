package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.BooleanSetting;
import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import com.ejemplo.atmospherebase.module.NumberSetting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.shapes.Shapes;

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

    public void submitBoxes(
            Minecraft client,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            RenderType renderType
    ) {
        if (!isEnabled() || client.player == null || client.level == null) {
            return;
        }

        for (Entity entity : client.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living) || living == client.player || !living.isAlive()) {
                continue;
            }

            boolean isPlayer = entity instanceof Player;
            if ((isPlayer && !players.isOn()) || (!isPlayer && !mobs.isOn())) {
                continue;
            }
            if (!invisible.isOn() && entity.isInvisible()) {
                continue;
            }
            if (client.player.distanceTo(entity) > range.number()) {
                continue;
            }

            int color = isPlayer ? 0xFF36B7FF : 0xFFFFB65C;
            collector.submitShapeOutline(
                    poseStack,
                    Shapes.create(entity.getBoundingBox()),
                    renderType,
                    color,
                    2.0F,
                    true
            );
        }
    }

    @Override
    public String suffix() {
        return range.integer() + "m";
    }
}
