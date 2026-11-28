package dev.primeclient.client.render;

import dev.primeclient.client.PrimeClient;
import dev.primeclient.client.PrimeClientClient;
import dev.primeclient.client.modules.ClientModule;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

public final class PrimeHud {
    private PrimeHud() {
    }

    public static void register() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                PrimeClient.id("hud"),
                PrimeHud::extract
        );
    }

    private static void extract(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }

        graphics.fill(7, 7, 132, 25, 0xA60A1424);
        graphics.fill(7, 7, 9, 25, PrimeClient.BLUE);
        graphics.text(client.font, "PrimeClient", 15, 11, PrimeClient.BLUE, true);

        int y = 30;
        for (ClientModule module : PrimeClientClient.modules().enabled()) {
            graphics.text(client.font, module.name(), 9, y, 0xFFEAF3FF, true);
            y += 11;
        }
    }
}
