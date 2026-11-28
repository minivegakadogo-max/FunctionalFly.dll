package dev.primeclient.client;

import dev.primeclient.client.gui.PrimeClickGui;
import dev.primeclient.client.modules.AutoSprintModule;
import dev.primeclient.client.modules.EntityEspModule;
import dev.primeclient.client.modules.FlyModule;
import dev.primeclient.client.modules.KillAuraModule;
import dev.primeclient.client.modules.ModuleManager;
import dev.primeclient.client.render.PrimeHud;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

public final class PrimeClientClient implements ClientModInitializer {
    private static final ModuleManager MODULES = new ModuleManager();
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(PrimeClient.id("main"));
    private static final KeyMapping OPEN_GUI = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.primeclient.open_gui",
                    InputConstants.Type.KEYBOARD,
                    InputConstants.KEY_RSHIFT,
                    CATEGORY
            )
    );

    @Override
    public void onInitializeClient() {
        MODULES.register(new KillAuraModule());
        MODULES.register(new FlyModule());
        MODULES.register(new AutoSprintModule());
        MODULES.register(new EntityEspModule());

        PrimeHud.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_GUI.consumeClick()) {
                if (client.player != null) {
                    client.gui.setScreen(new PrimeClickGui());
                }
            }
            MODULES.tick(client);
        });
    }

    public static ModuleManager modules() {
        return MODULES;
    }
}
