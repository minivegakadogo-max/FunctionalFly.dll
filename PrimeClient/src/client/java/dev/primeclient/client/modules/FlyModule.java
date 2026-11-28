package dev.primeclient.client.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Abilities;

public final class FlyModule extends ClientModule {
    private boolean previousMayfly;
    private boolean previousFlying;
    private float previousFlyingSpeed;
    private boolean captured;

    public FlyModule() {
        super("Fly", "Movement");
    }

    @Override
    public void onEnable(Minecraft client) {
        capture(client);
        apply(client);
    }

    @Override
    public void tick(Minecraft client) {
        apply(client);
    }

    @Override
    public void onDisable(Minecraft client) {
        restore(client);
    }

    private void capture(Minecraft client) {
        if (client.player == null) {
            return;
        }
        Abilities abilities = client.player.getAbilities();
        previousMayfly = abilities.mayfly;
        previousFlying = abilities.flying;
        previousFlyingSpeed = abilities.getFlyingSpeed();
        captured = true;
    }

    private void apply(Minecraft client) {
        if (client.player == null) {
            return;
        }
        Abilities abilities = client.player.getAbilities();
        abilities.mayfly = true;
        abilities.flying = true;
        abilities.setFlyingSpeed(0.10F);
    }

    private void restore(Minecraft client) {
        if (!captured || client.player == null) {
            captured = false;
            return;
        }
        Abilities abilities = client.player.getAbilities();
        abilities.mayfly = previousMayfly;
        abilities.flying = previousFlying;
        abilities.setFlyingSpeed(previousFlyingSpeed);
        captured = false;
    }
}
