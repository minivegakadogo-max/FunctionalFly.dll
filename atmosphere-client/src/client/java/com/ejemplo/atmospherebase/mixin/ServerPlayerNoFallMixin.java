package com.ejemplo.atmospherebase.mixin;

import com.ejemplo.atmospherebase.module.modules.NoFallModule;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerNoFallMixin {
    @Inject(method = "checkFallDamage", at = @At("HEAD"), cancellable = true)
    private void primeclient$preventFallDamage(
            double yMovement,
            boolean onGround,
            BlockState onState,
            BlockPos pos,
            CallbackInfo callbackInfo
    ) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (NoFallModule.shouldPreventServerFallDamage(player)) {
            player.resetFallDistance();
            callbackInfo.cancel();
        }
    }
}
