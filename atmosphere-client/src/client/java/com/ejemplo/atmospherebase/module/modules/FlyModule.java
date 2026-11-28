package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public final class FlyModule extends Module {
    private Boolean originalMayfly;
    private Boolean originalFlying;
    private UUID playerId;
    private boolean appliedToIntegratedServer;

    public FlyModule() {
        super("Fly", "Creative-style flight where the world grants flight; integrated single-player can enable it locally.", Category.MOVEMENT, false);
    }

    @Override
    public void onTick(Minecraft client) {
        if (client.player == null) {
            return;
        }

        if (originalMayfly == null || !client.player.getUUID().equals(playerId)) {
            playerId = client.player.getUUID();
            originalMayfly = client.player.getAbilities().mayfly;
            originalFlying = client.player.getAbilities().flying;
            appliedToIntegratedServer = false;
        }

        var abilities = client.player.getAbilities();
        abilities.mayfly = true;
        abilities.flying = true;

        MinecraftServer server = client.getSingleplayerServer();
        if (server != null && !appliedToIntegratedServer) {
            UUID id = playerId;
            boolean mayflyBefore = originalMayfly;
            boolean flyingBefore = originalFlying;
            server.execute(() -> {
                ServerPlayer serverPlayer = server.getPlayerList().getPlayer(id);
                if (serverPlayer != null) {
                    serverPlayer.getAbilities().mayfly = true;
                    serverPlayer.getAbilities().flying = true;
                    serverPlayer.onUpdateAbilities();
                }
            });
            appliedToIntegratedServer = true;
        }
    }

    @Override
    protected void onDisable() {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null && playerId != null && client.player.getUUID().equals(playerId)
                && originalMayfly != null && originalFlying != null) {
            client.player.getAbilities().mayfly = originalMayfly;
            client.player.getAbilities().flying = originalFlying;
        }

        MinecraftServer server = client.getSingleplayerServer();
        if (server != null && playerId != null && originalMayfly != null && originalFlying != null) {
            UUID id = playerId;
            boolean mayflyBefore = originalMayfly;
            boolean flyingBefore = originalFlying;
            server.execute(() -> {
                ServerPlayer serverPlayer = server.getPlayerList().getPlayer(id);
                if (serverPlayer != null) {
                    serverPlayer.getAbilities().mayfly = mayflyBefore;
                    serverPlayer.getAbilities().flying = flyingBefore && mayflyBefore;
                    serverPlayer.onUpdateAbilities();
                }
            });
        }

        originalMayfly = null;
        originalFlying = null;
        playerId = null;
        appliedToIntegratedServer = false;
    }
}
