package com.ejemplo.atmospherebase.gui;

import com.ejemplo.atmospherebase.AtmosphereClient;
import com.ejemplo.atmospherebase.module.modules.ESPModule;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public final class WorldOverlayRenderer {
    private static final RenderPipeline ESP_DEPTH_PIPELINE = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("prime_client", "pipeline/esp_depth"))
                    .withDepthStencilState(DepthStencilState.DEFAULT)
                    .build()
    );

    private static final RenderPipeline ESP_SEE_THROUGH_PIPELINE = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("prime_client", "pipeline/esp_see_through"))
                    .withDepthStencilState(Optional.empty())
                    .build()
    );

    private static final RenderType ESP_DEPTH_TYPE = RenderType.create(
            "prime_client_esp_depth",
            RenderSetup.builder(ESP_DEPTH_PIPELINE)
                    .withForcedSolidModelPhase()
                    .createRenderSetup()
    );

    private static final RenderType ESP_SEE_THROUGH_TYPE = RenderType.create(
            "prime_client_esp_see_through",
            RenderSetup.builder(ESP_SEE_THROUGH_PIPELINE)
                    .withForcedSolidModelPhase()
                    .createRenderSetup()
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

        Vec3 cameraPosition = context.levelState().cameraRenderState.pos;
        PoseStack poseStack = context.poseStack();
        SubmitNodeCollector collector = context.submitNodeCollector();
        RenderType renderType = esp.renderThroughWalls() ? ESP_SEE_THROUGH_TYPE : ESP_DEPTH_TYPE;

        poseStack.pushPose();
        try {
            poseStack.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);
            esp.submitBoxes(client, poseStack, collector, renderType);
        } finally {
            poseStack.popPose();
        }
    }
}
