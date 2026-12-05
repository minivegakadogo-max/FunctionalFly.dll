package com.ejemplo.atmospherebase.mixin;

import com.ejemplo.atmospherebase.module.modules.XRayModule;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FluidRenderer.class)
public abstract class FluidRendererXRayMixin {
    @Inject(method = "tesselate", at = @At("HEAD"), cancellable = true)
    private void primeclient$hideFluids(
            BlockAndTintGetter level,
            BlockPos pos,
            FluidRenderer.Output output,
            BlockState blockState,
            FluidState fluidState,
            CallbackInfo callbackInfo
    ) {
        if (XRayModule.shouldHideFluids()) {
            callbackInfo.cancel();
        }
    }

    @Inject(method = "isFaceOccludedByNeighbor", at = @At("HEAD"), cancellable = true)
    private static void primeclient$showFluidFacesThroughHiddenTerrain(
            net.minecraft.core.Direction direction,
            float height,
            BlockState neighbor,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> callbackInfo
    ) {
        if (XRayModule.isXrayActive() && !XRayModule.isOreBlock(neighbor)) {
            callbackInfo.setReturnValue(false);
        }
    }
}
