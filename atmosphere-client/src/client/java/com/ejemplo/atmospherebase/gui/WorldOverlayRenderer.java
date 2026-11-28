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
            List<Line> espLines = new ArrayList<>();
            esp.appendLines(client, espLines);
            if (!espLines.isEmpty()) {
                context.submitNodeCollector().submitGizmoPrimitives(
                        new Group(false, espLines, List.of(), List.of(), List.of(), List.of()),
                        camera,
                        esp.renderThroughWalls()
                );
            }
        }

        XRayModule xray = manager.getModule(XRayModule.class);
        if (xray != null && xray.isEnabled()) {
            List<Line> oreLines = new ArrayList<>();
            xray.appendLines(oreLines);
            if (!oreLines.isEmpty()) {
                context.submitNodeCollector().submitGizmoPrimitives(
                        new Group(false, oreLines, List.of(), List.of(), List.of(), List.of()),
                        camera,
                        true
                );
            }
        }
    }
}
