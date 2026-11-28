package com.ejemplo.atmospherebase.gui;

import com.ejemplo.atmospherebase.AtmosphereClient;
import com.ejemplo.atmospherebase.module.modules.ESPModule;
import com.ejemplo.atmospherebase.module.modules.XRayModule;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives.Group;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives.Line;

import java.util.ArrayList;
import java.util.List;

public final class WorldOverlayRenderer {
    private WorldOverlayRenderer() {
    }

    public static void register() {
        LevelRenderEvents.BEFORE_GIZMOS.register(WorldOverlayRenderer::render);
    }

    private static void render(LevelRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) {
            return;
        }

        var manager = AtmosphereClient.getInstance().moduleManager();
        var camera = context.levelState().cameraRenderState;

        ESPModule esp = manager.getModule(ESPModule.class);
        if (esp != null && esp.isEnabled()) {
            List<Line> lines = new ArrayList<>();
            esp.appendLines(client, lines);
            if (!lines.isEmpty()) {
                Group group = new Group(true, lines, List.of(), List.of(), List.of(), List.of());
                context.submitNodeCollector().submitGizmoPrimitives(group, camera, false);
                if (esp.renderThroughWalls()) {
                    context.submitNodeCollector().submitGizmoPrimitives(group, camera, true);
                }
            }
        }

        XRayModule xray = manager.getModule(XRayModule.class);
        if (xray != null && xray.isEnabled()) {
            List<Line> lines = new ArrayList<>();
            xray.appendLines(client, lines);
            if (!lines.isEmpty()) {
                Group group = new Group(true, lines, List.of(), List.of(), List.of(), List.of());
                context.submitNodeCollector().submitGizmoPrimitives(group, camera, false);
                if (xray.renderThroughWalls()) {
                    context.submitNodeCollector().submitGizmoPrimitives(group, camera, true);
                }
            }
        }
    }
}
