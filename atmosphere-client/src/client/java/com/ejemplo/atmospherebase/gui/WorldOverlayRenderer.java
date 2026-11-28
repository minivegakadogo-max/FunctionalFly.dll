package com.ejemplo.atmospherebase.gui;

import com.ejemplo.atmospherebase.AtmosphereClient;
import com.ejemplo.atmospherebase.module.modules.ESPModule;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives.Group;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives.Line;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class WorldOverlayRenderer {
    private static final RenderPipeline ESP_SEE_THROUGH_PIPELINE = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("prime_client", "pipeline/esp_see_through"))
                    .withDepthStencilState(Optional.empty())
                    .build()
    );

    private static final RenderType ESP_SEE_THROUGH_TYPE = RenderType.create(
            "prime_client_esp_see_through",
            RenderSetup.builder(ESP_SEE_THROUGH_PIPELINE).createRenderSetup()
    );

    private WorldOverlayRenderer() {
    }

    public static void register() {
        LevelRenderEvents.COLLECT_SUBMITS.register(WorldOverlayRenderer::collect);
    }

    private static void collect(LevelRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) {
            return;
        }

        ESPModule esp = AtmosphereClient.getInstance()
                .moduleManager()
                .getModule(ESPModule.class);
        if (esp == null || !esp.isEnabled()) {
            return;
        }

        List<Line> lines = new ArrayList<>();
        esp.appendLines(client, lines);
        if (!lines.isEmpty()) {
            Group depthTested = new Group(true, lines, List.of(), List.of(), List.of(), List.of());
            context.submitNodeCollector().submitGizmoPrimitives(
                    depthTested,
                    context.levelState().cameraRenderState,
                    false
            );
        }

        if (!esp.renderThroughWalls()) {
            return;
        }

        PoseStack poseStack = context.poseStack();
        Vec3 cameraPosition = context.levelState().cameraRenderState.pos;
        poseStack.pushPose();
        poseStack.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);
        SubmitNodeCollector collector = context.submitNodeCollector();
        esp.submitThroughWalls(client, poseStack, collector, ESP_SEE_THROUGH_TYPE);
        poseStack.popPose();
    }
}
