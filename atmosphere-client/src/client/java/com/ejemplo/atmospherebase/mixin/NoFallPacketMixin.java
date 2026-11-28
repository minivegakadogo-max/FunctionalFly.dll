package com.ejemplo.atmospherebase.mixin;

import com.ejemplo.atmospherebase.module.modules.NoFallModule;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerboundMovePlayerPacket.class)
public abstract class NoFallPacketMixin {
    @Shadow
    @Final
    @Mutable
    protected boolean onGround;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void primeclient$spoofGroundWhileFalling(
            double x,
            double y,
            double z,
            float yRot,
            float xRot,
            boolean onGround,
            boolean horizontalCollision,
            boolean hasPos,
            boolean hasRot,
            CallbackInfo callbackInfo
    ) {
        if (NoFallModule.shouldSpoofGroundPacket()) {
            this.onGround = true;
        }
    }
}
