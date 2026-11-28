package com.ejemplo.atmospherebase.gui;

import com.ejemplo.atmospherebase.AtmosphereClient;
import com.ejemplo.atmospherebase.module.Module;
import com.ejemplo.atmospherebase.module.modules.CoordinatesModule;
import com.ejemplo.atmospherebase.module.modules.HudModule;
import com.ejemplo.atmospherebase.module.modules.SessionStatsModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;
import java.util.Locale;

public final class HudRenderer {
    private HudRenderer() {
    }

    public static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.gui.hud.isHidden()) {
            return;
        }

        var manager = AtmosphereClient.getInstance().moduleManager();
        int screenWidth = graphics.guiWidth();
        int screenHeight = graphics.guiHeight();

        if (manager.isEnabled(HudModule.class)) {
            renderArrayList(graphics, client, manager.getEnabledModules(), screenWidth);
        }

        if (manager.isEnabled(CoordinatesModule.class)) {
            String coordinates = String.format(
                    Locale.ROOT,
                    "XYZ  %.1f  /  %.1f  /  %.1f",
                    client.player.getX(),
                    client.player.getY(),
                    client.player.getZ()
            );
            int y = screenHeight - 22;
            int width = client.font.width(coordinates);
            graphics.fill(6, y - 4, width + 16, y + 12, 0xB8141420);
            graphics.fill(6, y - 4, 8, y + 12, 0xFF8A6CFF);
            graphics.text(client.font, coordinates, 13, y, 0xFFFFFFFF, true);
        }

        if (manager.isEnabled(SessionStatsModule.class)) {
            long elapsed = Math.max(0L, (System.currentTimeMillis() - AtmosphereClient.getInstance().sessionStartMillis()) / 1000L);
            String timer = String.format(
                    Locale.ROOT,
                    "SESSION  %02d:%02d:%02d",
                    elapsed / 3600,
                    (elapsed % 3600) / 60,
                    elapsed % 60
            );
            int width = client.font.width(timer);
            int x = screenWidth - width - 18;
            graphics.fill(x - 6, 6, screenWidth - 6, 24, 0xB8141420);
            graphics.fill(x - 6, 6, x - 4, 24, 0xFF8A6CFF);
            graphics.text(client.font, timer, x, 11, 0xFFE5E0FF, true);
        }
    }

    private static void renderArrayList(
            GuiGraphicsExtractor graphics,
            Minecraft client,
            List<Module> enabled,
            int screenWidth
    ) {
        int y = 8;
        String title = "ATMOSPHERE";
        int titleWidth = client.font.width(title);
        graphics.fill(screenWidth - titleWidth - 18, y - 3, screenWidth - 6, y + 15, 0xD9141420);
        graphics.fill(screenWidth - 8, y - 3, screenWidth - 6, y + 15, 0xFF8A6CFF);
        graphics.text(client.font, title, screenWidth - titleWidth - 14, y, 0xFFE5E0FF, true);
        y += 21;

        for (Module module : enabled) {
            String name = module.name();
            int width = client.font.width(name);
            int x = screenWidth - width - 14;
            graphics.fill(x - 4, y - 2, screenWidth - 6, y + 12, 0xA9141420);
            graphics.fill(screenWidth - 8, y - 2, screenWidth - 6, y + 12, 0xFF8A6CFF);
            graphics.text(client.font, name, x, y, 0xFFFFFFFF, true);
            y += 15;
        }
    }
}
