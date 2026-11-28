package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;

public final class VectorDriveModule extends Module {
    private double velocityX;
    private double velocityY;
    private double velocityZ;

    public VectorDriveModule() {
        super("Vector Drive", "Momentum flight: build speed, coast, brake and steer in the air.", Category.MOVEMENT, false);
    }

    @Override
    protected void onEnable() {
        velocityX = velocityY = velocityZ = 0.0;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) player.setNoGravity(true);
    }

    @Override
    protected void onDisable() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            player.setNoGravity(false);
            player.setDeltaMovement(velocityX * 0.35, 0.0, velocityZ * 0.35);
        }
        velocityX = velocityY = velocityZ = 0.0;
    }

    @Override
    public void onTick(Minecraft client) {
        LocalPlayer player = client.player;
        Options options = client.options;
        if (player == null || options == null || client.level == null) return;

        player.setNoGravity(true);
        double forward = (options.keyUp.isDown() ? 1.0 : 0.0)
            - (options.keyDown.isDown() ? 1.0 : 0.0);
        double strafe = (options.keyRight.isDown() ? 1.0 : 0.0)
            - (options.keyLeft.isDown() ? 1.0 : 0.0);

        double yaw = Math.toRadians(player.getYRot());
        double wishX = -Math.sin(yaw) * forward - Math.cos(yaw) * strafe;
        double wishZ =  Math.cos(yaw) * forward - Math.sin(yaw) * strafe;
        double wishLength = Math.hypot(wishX, wishZ);
        if (wishLength > 1.0e-6) {
            wishX /= wishLength;
            wishZ /= wishLength;
        }

        boolean steering = wishLength > 1.0e-6;
        boolean boost = options.keySprint.isDown();
        double acceleration = boost ? 0.085 : 0.045;
        double glide = steering ? 0.985 : 0.925;
        velocityX = (velocityX + wishX * acceleration) * glide;
        velocityZ = (velocityZ + wishZ * acceleration) * glide;

        double maxHorizontal = boost ? 1.35 : 0.78;
        double horizontalSpeed = Math.hypot(velocityX, velocityZ);
        if (horizontalSpeed > maxHorizontal) {
            velocityX = velocityX / horizontalSpeed * maxHorizontal;
            velocityZ = velocityZ / horizontalSpeed * maxHorizontal;
        }

        if (options.keyJump.isDown()) velocityY = Math.min(0.52, velocityY + 0.055);
        else if (options.keyShift.isDown()) velocityY = Math.max(-0.52, velocityY - 0.055);
        else velocityY *= 0.86;

        player.setDeltaMovement(velocityX, velocityY, velocityZ);
    }
}
