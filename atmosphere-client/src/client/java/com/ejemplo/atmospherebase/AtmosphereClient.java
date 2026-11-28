package com.ejemplo.atmospherebase;

import com.ejemplo.atmospherebase.gui.AtmosphereScreen;
import com.ejemplo.atmospherebase.gui.HudRenderer;
import com.ejemplo.atmospherebase.gui.WorldOverlayRenderer;
import com.ejemplo.atmospherebase.module.ModuleManager;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class AtmosphereClient implements ClientModInitializer {
    private static AtmosphereClient instance;

    private final ModuleManager moduleManager = new ModuleManager();
    private final long sessionStartMillis = System.currentTimeMillis();
    private KeyMapping openGuiKey;

    @Override
    public void onInitializeClient() {
        instance = this;

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("prime_client", "general")
        );
        this.openGuiKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.prime_client.clickgui",
                InputConstants.KEY_RSHIFT,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (this.openGuiKey.consumeClick()) {
                if (client.gui.screen() == null) {
                    client.gui.setScreen(new AtmosphereScreen(this.moduleManager));
                }
            }
            this.moduleManager.tick(client);
        });

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("prime_client", "main_hud"),
                (graphics, deltaTracker) -> HudRenderer.render(graphics)
        );

        WorldOverlayRenderer.register();
    }

    public static AtmosphereClient getInstance() {
        if (instance == null) {
            throw new IllegalStateException("PrimeClient has not been initialized");
        }
        return instance;
    }

    public ModuleManager moduleManager() {
        return moduleManager;
    }

    public long sessionStartMillis() {
        return sessionStartMillis;
    }
}
