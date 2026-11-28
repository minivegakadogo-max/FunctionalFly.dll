package com.giga.fly;

public final class FlyState {
    private static final float[] SPEEDS = {1.0f, 1.5f, 2.0f, 3.0f};

    public static volatile boolean enabled = false;
    public static volatile float speedMultiplier = 1.0f;

    private FlyState() {
    }

    public static float nextSpeedMultiplier() {
        int current = 0;
        for (int i = 0; i < SPEEDS.length; i++) {
            if (Math.abs(SPEEDS[i] - speedMultiplier) < 0.001f) {
                current = i;
                break;
            }
        }
        speedMultiplier = SPEEDS[(current + 1) % SPEEDS.length];
        return speedMultiplier;
    }

    public static String speedLabel() {
        return "x" + (speedMultiplier == (int) speedMultiplier
                ? Integer.toString((int) speedMultiplier)
                : Float.toString(speedMultiplier));
    }
}
