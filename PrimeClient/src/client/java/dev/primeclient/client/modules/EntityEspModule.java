package dev.primeclient.client.modules;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

public final class EntityEspModule extends ClientModule {
    private static final double RANGE = 48.0D;
    private final Set<LivingEntity> outlined = Collections.newSetFromMap(new IdentityHashMap<>());

    public EntityEspModule() {
        super("EntityESP", "Render");
    }

    @Override
    public void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            return;
        }

        for (LivingEntity entity : client.level.getEntitiesOfClass(
                LivingEntity.class,
                client.player.getBoundingBox().inflate(RANGE),
                candidate -> candidate != client.player && candidate.isAlive()
        )) {
            entity.setGlowingTag(true);
            outlined.add(entity);
        }
    }

    @Override
    public void onDisable(Minecraft client) {
        for (LivingEntity entity : outlined) {
            if (entity != null) {
                entity.setGlowingTag(false);
            }
        }
        outlined.clear();
    }
}
