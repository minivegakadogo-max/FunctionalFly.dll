package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import com.ejemplo.atmospherebase.module.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public final class NoFallModule extends Module {
    private final NumberSetting threshold = add(
            new NumberSetting("Fall Threshold", 3.0, 1.0, 12.0, 0.5)
    );

    public NoFallModule() {
        super(
                "NoFall",
                "Prevents fall damage in an integrated single-player world. Remote servers control their own fall damage.",
                Category.MOVEMENT,
                false
        );
    }

    @Override
    public void onTick(Minecraft client) {
        if (client.player == null || client.player.onGround()) {
            return;
        }

        MinecraftServer server = client.getSingleplayerServer();
        if (server == null) {
            return;
        }

        double requiredFall = threshold.number();
        if (client.player.getDeltaMovement().y >= 0.0 || client.player.fallDistance < requiredFall) {
            return;
        }

        UUID playerId = client.player.getUUID();
        client.player.resetFallDistance();

        server.execute(() -> {
            ServerPlayer serverPlayer = server.getPlayerList().getPlayer(playerId);
            if (serverPlayer == null || serverPlayer.onGround()) {
                return;
            }

            if (serverPlayer.getDeltaMovement().y < 0.0 && serverPlayer.fallDistance >= requiredFall) {
                serverPlayer.resetFallDistance();
            }
        });
    }

    @Override
    public String suffix() {
        return "SP";
    }
}
