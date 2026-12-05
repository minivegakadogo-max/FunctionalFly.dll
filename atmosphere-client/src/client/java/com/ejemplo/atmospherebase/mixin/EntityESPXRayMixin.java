package com.ejemplo.atmospherebase.mixin;

import com.ejemplo.atmospherebase.module.modules.ESPModule;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityESPXRayMixin {
    @Inject(method = "isCurrentlyGlowing", at = @At("HEAD"), cancellable = true)
    private void primeclient$forceOutline(CallbackInfoReturnable<Boolean> callbackInfo) {
        Entity entity = (Entity) (Object) this;
        if (ESPModule.shouldRenderOutline(entity)) {
            callbackInfo.setReturnValue(true);
        }
    }

    @Inject(method = "isInvisible", at = @At("RETURN"), cancellable = true)
    private void primeclient$showConfiguredInvisibleTargets(CallbackInfoReturnable<Boolean> callbackInfo) {
        if (!callbackInfo.getReturnValueZ()) {
            return;
        }

        Entity entity = (Entity) (Object) this;
        if (ESPModule.shouldRevealInvisible(entity)) {
            callbackInfo.setReturnValue(false);
        }
    }
}
