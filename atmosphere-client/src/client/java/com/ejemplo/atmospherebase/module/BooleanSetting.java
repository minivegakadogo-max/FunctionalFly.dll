package com.ejemplo.atmospherebase.module;

import java.util.function.BooleanSupplier;

public final class BooleanSetting extends Setting<Boolean> {
    private boolean value;

    public BooleanSetting(String name, boolean initial) {
        super(name);
        this.value = initial;
    }

    public BooleanSetting(String name, boolean initial, BooleanSupplier visible) {
        super(name, visible);
        this.value = initial;
    }

    @Override
    public Boolean value() {
        return value;
    }

    public boolean isOn() {
        return value;
    }

    public void toggle() {
        value = !value;
    }

    @Override
    public String displayValue() {
        return value ? "ON" : "OFF";
    }

    @Override
    public void increment() {
        toggle();
    }

    @Override
    public void decrement() {
        toggle();
    }
}
