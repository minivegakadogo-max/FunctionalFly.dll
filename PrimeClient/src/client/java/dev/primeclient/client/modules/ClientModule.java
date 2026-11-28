package dev.primeclient.client.modules;

import net.minecraft.client.Minecraft;

public abstract class ClientModule {
    private final String name;
    private final String category;
    private boolean enabled;

    protected ClientModule(String name, String category) {
        this.name = name;
        this.category = category;
    }

    public final String name() {
        return name;
    }

    public final String category() {
        return category;
    }

    public final boolean enabled() {
        return enabled;
    }

    public final void toggle(Minecraft client) {
        setEnabled(!enabled, client);
    }

    public final void setEnabled(boolean next, Minecraft client) {
        if (enabled == next) {
            return;
        }
        enabled = next;
        if (next) {
            onEnable(client);
        } else {
            onDisable(client);
        }
    }

    public void onEnable(Minecraft client) {
    }

    public void onDisable(Minecraft client) {
    }

    public void tick(Minecraft client) {
    }
}
