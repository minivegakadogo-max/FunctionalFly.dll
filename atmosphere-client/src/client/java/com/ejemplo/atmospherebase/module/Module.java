package com.ejemplo.atmospherebase.module;

import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class Module {
    private final String name;
    private final String description;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;

    protected Module(String name, String description, Category category, boolean enabled) {
        this.name = Objects.requireNonNull(name);
        this.description = Objects.requireNonNull(description);
        this.category = Objects.requireNonNull(category);
        this.enabled = enabled;
    }

    protected final <T extends Setting<?>> T add(T setting) {
        settings.add(Objects.requireNonNull(setting));
        return setting;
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

    public void onSettingsChanged() {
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

    public final List<Setting<?>> settings() {
        return List.copyOf(settings);
    }

    public String suffix() {
        return "";
    }
}
