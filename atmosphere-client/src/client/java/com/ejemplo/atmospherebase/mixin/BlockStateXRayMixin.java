package com.ejemplo.atmospherebase.mixin;

import com.ejemplo.atmospherebase.module.modules.XRayModule;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.level.block.state.BlockBehaviour$BlockStateBase")
public abstract class BlockStateXRayMixin {
    @Inject(method = "isSolidRender", at = @At("HEAD"), cancellable = true)
    private void primeclient$doNotOccludeHiddenTerrain(CallbackInfoReturnable<Boolean> callbackInfo) {
        BlockState state = (BlockState) (Object) this;
        if (XRayModule.isXrayActive() && !XRayModule.isOreBlock(state)) {
            callbackInfo.setReturnValue(false);
        }
    }
}
