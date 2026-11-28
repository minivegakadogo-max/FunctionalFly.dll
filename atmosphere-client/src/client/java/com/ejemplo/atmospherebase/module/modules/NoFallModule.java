package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.AtmosphereClient;
import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import com.ejemplo.atmospherebase.module.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public final class NoFallModule extends Module {
    private final NumberSetting startDistance = add(
            new NumberSetting("Start Distance", 0.0, 0.0, 3.0, 0.1)
    );

    public NoFallModule() {
        super(
                "NoFall",
                "Marks outgoing movement packets grounded while falling; servers may validate or reject the flag.",
                Category.MOVEMENT,
                false
        );
    }

    public static boolean shouldSpoofGroundPacket() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) {
            return false;
        }

        try {
            NoFallModule module = AtmosphereClient.getInstance()
                    .moduleManager()
                    .getModule(NoFallModule.class);
            return module != null && module.isEnabled() && module.shouldSpoof(client.player);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    private boolean shouldSpoof(Player player) {
        return !player.onGround()
                && player.fallDistance > startDistance.number()
                && player.getDeltaMovement().y < -0.003
                && !player.isFallFlying()
                && !player.isInWater()
                && !player.isInLava()
                && !player.isPassenger();
    }

    @Override
    public String suffix() {
        return "Packet";
    }
}
