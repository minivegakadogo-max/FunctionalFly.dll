package dev.primeclient.client.modules;

import net.minecraft.client.Minecraft;

public final class AutoSprintModule extends ClientModule {
    public AutoSprintModule() {
        super("AutoSprint", "Movement");
    }

    @Override
    public void tick(Minecraft client) {
        if (client.player != null && client.player.isAlive()) {
            client.player.setSprinting(true);
        }
    }
}
