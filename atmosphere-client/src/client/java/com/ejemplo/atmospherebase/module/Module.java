package com.ejemplo.atmospherebase.module;

import net.minecraft.client.Minecraft;

public abstract class Module {
    private final String name;
    private final String description;
    private final Category category;
    private boolean enabled;

    protected Module(String name, String description, Category category, boolean enabled) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = enabled;
    }

    public final void toggle() {
        setEnabled(!enabled);
    }

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) {
            return;
        }
        this.enabled = enabled;
        if (enabled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    public void onTick(Minecraft client) {
    }

    public final String name() {
        return name;
    }

    public final int nameLength() {
        return name.length();
    }

    public final String description() {
        return description;
    }

    public final Category category() {
        return category;
    }

    public final boolean isEnabled() {
        return enabled;
    }
}
