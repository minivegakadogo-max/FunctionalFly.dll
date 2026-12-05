package com.ejemplo.atmospherebase.mixin;

import com.ejemplo.atmospherebase.module.modules.XRayModule;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.AltModelBlockRendererImpl")
public abstract class IndigoBlockRendererXRayMixin {
    @Shadow
    private BlockState blockState;

    @Inject(method = "shouldCullFace", at = @At("HEAD"), cancellable = true)
    private void primeclient$keepOreFaces(Direction direction, CallbackInfoReturnable<Boolean> callbackInfo) {
        if (XRayModule.isXrayActive() && blockState != null && XRayModule.isOreBlock(blockState)) {
            callbackInfo.setReturnValue(false);
        }
    }

    @Inject(method = "transform", at = @At("HEAD"))
    private void primeclient$disableOreAmbientOcclusion(
            MutableQuadView quad,
            CallbackInfoReturnable<Boolean> callbackInfo
    ) {
        if (XRayModule.isXrayActive() && blockState != null && XRayModule.isOreBlock(blockState)) {
            quad.ambientOcclusion(TriState.FALSE);
            quad.emissive(true);
        }
    }

    @Inject(method = "transform", at = @At("RETURN"), cancellable = true)
    private void primeclient$filterTerrainQuads(
            MutableQuadView quad,
            CallbackInfoReturnable<Boolean> callbackInfo
    ) {
        if (!XRayModule.isXrayActive() || !callbackInfo.getReturnValueZ()) {
            return;
        }

        if (blockState != null && XRayModule.isOreBlock(blockState)) {
            for (int vertex = 0; vertex < 4; vertex++) {
                quad.lightmap(vertex, 0x00F000F0);
                quad.color(vertex, quad.color(vertex) | 0xFF000000);
            }
            return;
        }

        callbackInfo.setReturnValue(false);
    }
}
