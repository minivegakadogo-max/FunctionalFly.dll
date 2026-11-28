package com.ejemplo.atmospherebase.module;

import java.util.function.BooleanSupplier;

public final class NumberSetting extends Setting<Double> {
    private final double minimum;
    private final double maximum;
    private final double step;
    private double value;

    public NumberSetting(String name, double initial, double minimum, double maximum, double step) {
        super(name);
        this.minimum = minimum;
        this.maximum = maximum;
        this.step = step;
        set(initial);
    }

    public NumberSetting(String name, double initial, double minimum, double maximum, double step, BooleanSupplier visible) {
        super(name, visible);
        this.minimum = minimum;
        this.maximum = maximum;
        this.step = step;
        set(initial);
    }

    public double minimum() {
        return minimum;
    }

    public double maximum() {
        return maximum;
    }

    public double number() {
        return value;
    }

    public int integer() {
        return (int) Math.round(value);
    }

    public void set(double next) {
        double clamped = Math.max(minimum, Math.min(maximum, next));
        double steps = Math.round((clamped - minimum) / step);
        value = Math.max(minimum, Math.min(maximum, minimum + steps * step));
    }

    @Override
    public Double value() {
        return value;
    }

    @Override
    public String displayValue() {
        return Math.abs(value - Math.rint(value)) < 0.00001
                ? Integer.toString((int) Math.rint(value))
                : String.format(java.util.Locale.ROOT, "%.2f", value);
    }

    @Override
    public void increment() {
        set(value + step);
    }

    @Override
    public void decrement() {
        set(value - step);
    }
}
