package com.ejemplo.atmospherebase.mixin;

import com.ejemplo.atmospherebase.module.modules.XRayModule;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ModelBlockRenderer.class)
public abstract class ModelBlockRendererXRayMixin {
    @Inject(method = "tesselateBlock", at = @At("HEAD"), cancellable = true)
    private void primeclient$hideNonOreModels(
            BlockQuadOutput output,
            float x,
            float y,
            float z,
            BlockAndTintGetter level,
            BlockPos pos,
            BlockState blockState,
            BlockStateModel model,
            long seed,
            CallbackInfo callbackInfo
    ) {
        if (XRayModule.isXrayActive() && !XRayModule.isOreBlock(blockState)) {
            callbackInfo.cancel();
        }
    }

    @Inject(
            method = "shouldRenderFace(Lnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void primeclient$exposeAllOreFaces(
            BlockAndTintGetter level,
            BlockPos pos,
            BlockState state,
            Direction direction,
            BlockPos neighborPos,
            CallbackInfoReturnable<Boolean> callbackInfo
    ) {
        if (XRayModule.isXrayActive() && XRayModule.isOreBlock(state)) {
            callbackInfo.setReturnValue(true);
        }
    }
}
