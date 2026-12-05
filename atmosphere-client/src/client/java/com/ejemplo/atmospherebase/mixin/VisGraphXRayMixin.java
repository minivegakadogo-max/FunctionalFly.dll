package com.ejemplo.atmospherebase.mixin;

import com.ejemplo.atmospherebase.module.modules.XRayModule;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VisGraph.class)
public abstract class VisGraphXRayMixin {
    @Inject(method = "setOpaque", at = @At("HEAD"), cancellable = true)
    private void primeclient$keepHiddenTerrainOutOfOcclusionGraph(BlockPos position, CallbackInfo callbackInfo) {
        if (XRayModule.isXrayActive()) {
            callbackInfo.cancel();
        }
    }
}
