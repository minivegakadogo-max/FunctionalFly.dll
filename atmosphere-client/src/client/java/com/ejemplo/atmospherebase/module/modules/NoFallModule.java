package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public final class NoFallModule extends Module {
    private static volatile UUID protectedPlayerUuid;

    public NoFallModule() {
        super(
                "NoFall",
                "Prevents fall damage for your player in an integrated single-player world.",
                Category.MOVEMENT,
                false
        );
    }

    @Override
    public void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.getSingleplayerServer() == null) {
            protectedPlayerUuid = null;
            return;
        }

        protectedPlayerUuid = client.player.getUUID();
        client.player.resetFallDistance();
    }

    @Override
    protected void onDisable() {
        protectedPlayerUuid = null;
    }

    public static boolean shouldPreventServerFallDamage(ServerPlayer player) {
        UUID protectedId = protectedPlayerUuid;
        return protectedId != null && protectedId.equals(player.getUUID());
    }

    @Override
    public String suffix() {
        return "SP";
    }
}
