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
        var collector = context.submitNodeCollector();

        ESPModule esp = manager.getModule(ESPModule.class);
        if (esp != null && esp.isEnabled()) {
            List<Line> lines = new ArrayList<>();
            esp.appendLines(client, lines);
            submitLines(collector, camera, lines, esp.renderThroughWalls());
        }

        XRayModule xray = manager.getModule(XRayModule.class);
        if (xray != null && xray.isEnabled()) {
            List<Line> lines = new ArrayList<>();
            xray.appendLines(client, lines);
            submitLines(collector, camera, lines, xray.renderThroughWalls());
        }
    }

    private static void submitLines(
            net.minecraft.client.renderer.SubmitNodeCollector collector,
            net.minecraft.client.renderer.state.CameraRenderState camera,
            List<Line> lines,
            boolean throughWalls
    ) {
        if (lines.isEmpty()) {
            return;
        }

        Group opaqueGroup = new Group(true, lines, List.of(), List.of(), List.of(), List.of());
        collector.submitGizmoPrimitives(opaqueGroup, camera, false);
        if (throughWalls) {
            collector.submitGizmoPrimitives(opaqueGroup, camera, true);
        }
    }
}
