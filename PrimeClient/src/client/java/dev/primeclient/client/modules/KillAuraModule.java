package dev.primeclient.client.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;

public final class KillAuraModule extends ClientModule {
    private static final double RANGE = 3.2D;
    private static final float COOLDOWN_THRESHOLD = 0.92F;

    public KillAuraModule() {
        super("KillAura", "Combat");
    }

    @Override
    public void tick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null) {
            return;
        }

        var player = client.player;
        if (player.getAttackStrengthScale(0.0F) < COOLDOWN_THRESHOLD) {
            return;
        }

        var searchBox = player.getBoundingBox().inflate(RANGE);
        LivingEntity target = client.level.getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> entity != player && entity.isAlive() && !entity.isSpectator()
        ).stream().min((first, second) ->
                Double.compare(first.distanceToSqr(player), second.distanceToSqr(player))
        ).orElse(null);

        if (target == null || target.distanceToSqr(player) > RANGE * RANGE) {
            return;
        }

        double dx = target.getX() - player.getX();
        double dy = target.getEyeY() - player.getEyeY();
        double dz = target.getZ() - player.getZ();
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);

        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0D);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horizontalDistance));
        player.setYRot(yaw);
        player.setXRot(pitch);

        client.gameMode.attack(player, target);
        player.swing(
                InteractionHand.MAIN_HAND,
                player.getItemInHand(InteractionHand.MAIN_HAND).getInteractAnimation(),
                false
        );
    }
}
