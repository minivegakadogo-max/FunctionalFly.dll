package com.ejemplo.atmospherebase.module;

import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;

public final class ModeSetting extends Setting<String> {
    private final List<String> modes;
    private int index;

    public ModeSetting(String name, String initial, String... modes) {
        super(name);
        this.modes = List.copyOf(Arrays.asList(modes));
        this.index = Math.max(0, this.modes.indexOf(initial));
    }

    public ModeSetting(String name, String initial, BooleanSupplier visible, String... modes) {
        super(name, visible);
        this.modes = List.copyOf(Arrays.asList(modes));
        this.index = Math.max(0, this.modes.indexOf(initial));
    }

    @Override
    public String value() {
        return modes.get(index);
    }

    public boolean is(String mode) {
        return value().equalsIgnoreCase(mode);
    }

    @Override
    public String displayValue() {
        return value();
    }

    @Override
    public void increment() {
        index = (index + 1) % modes.size();
    }

    @Override
    public void decrement() {
        index = (index - 1 + modes.size()) % modes.size();
    }
}
