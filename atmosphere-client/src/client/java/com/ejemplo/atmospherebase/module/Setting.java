package com.ejemplo.atmospherebase.module;

import java.util.Objects;
import java.util.function.BooleanSupplier;

public abstract class Setting<T> {
    private final String name;
    private final BooleanSupplier visible;

    protected Setting(String name) {
        this(name, () -> true);
    }

    protected Setting(String name, BooleanSupplier visible) {
        this.name = Objects.requireNonNull(name);
        this.visible = Objects.requireNonNull(visible);
    }

    public final String name() {
        return name;
    }

    public boolean isVisible() {
        return visible.getAsBoolean();
    }

    public abstract T value();

    public abstract String displayValue();

    public abstract void increment();

    public abstract void decrement();
}
