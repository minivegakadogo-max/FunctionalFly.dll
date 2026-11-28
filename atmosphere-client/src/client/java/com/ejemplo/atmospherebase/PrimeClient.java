package com.ejemplo.atmospherebase;

import com.ejemplo.atmospherebase.gui.HudRenderer;
import com.ejemplo.atmospherebase.gui.PrimeClickGui;
import com.ejemplo.atmospherebase.module.ModuleManager;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class PrimeClient implements ClientModInitializer {
    public static final String MOD_ID = "primeclient";
    private static PrimeClient instance;

    private final ModuleManager modules = new ModuleManager();
    private final long startedAt = System.currentTimeMillis();
    private KeyMapping openGui;

    @Override
    public void onInitializeClient() {
        instance = this;
        KeyMapping.Category category = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MOD_ID, "general")
        );
        openGui = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.primeclient.clickgui",
            InputConstants.KEY_RSHIFT,
            category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.consumeClick()) {
                if (client.gui.screen() == null) {
                    client.gui.setScreen(new PrimeClickGui(modules));
                }
            }
            modules.tick(client);
        });

        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath(MOD_ID, "prime_hud"),
            (graphics, deltaTracker) -> HudRenderer.render(graphics)
        );
    }

    public static PrimeClient getInstance() {
        if (instance == null) throw new IllegalStateException("PrimeClient is not initialized");
        return instance;
    }

    public ModuleManager modules() { return modules; }
    public long startedAt() { return startedAt; }
}
