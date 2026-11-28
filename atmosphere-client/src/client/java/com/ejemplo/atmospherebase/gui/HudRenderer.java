package com.ejemplo.atmospherebase.gui;

import com.ejemplo.atmospherebase.AtmosphereClient;
import com.ejemplo.atmospherebase.module.Module;
import com.ejemplo.atmospherebase.module.modules.CoordinatesModule;
import com.ejemplo.atmospherebase.module.modules.HudModule;
import com.ejemplo.atmospherebase.module.modules.SeedModule;
import com.ejemplo.atmospherebase.module.modules.SessionStatsModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;
import java.util.Locale;

public final class HudRenderer {
    private static final int NAVY = 0xE5092038;
    private static final int BLUE = 0xFF279DEB;
    private static final int ROYAL_BLUE = 0xFF355FC9;
    private static final int LIGHT_BLUE = 0xFF8ED7FF;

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
            drawPanel(graphics, client, coordinates, 7, screenHeight - 22, 0xFFFFFFFF);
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
            drawPanel(graphics, client, timer, screenWidth - client.font.width(timer) - 13, 8, LIGHT_BLUE);
        }

        if (manager.isEnabled(SeedModule.class)) {
            SeedModule seed = manager.getModule(SeedModule.class);
            if (seed != null) {
                String label = seed.getSeedLabel(client);
                drawPanel(graphics, client, label, 7, screenHeight - 40, 0xFFFFFFFF);
            }
        }
    }

    private static void drawPanel(
            GuiGraphicsExtractor graphics,
            Minecraft client,
            String text,
            int x,
            int y,
            int color
    ) {
        int width = client.font.width(text);
        graphics.fill(x - 5, y - 3, x + width + 5, y + 13, NAVY);
        graphics.fill(x - 5, y - 3, x - 3, y + 13, ROYAL_BLUE);
        graphics.text(client.font, text, x, y, color, true);
    }

    private static void renderArrayList(
            GuiGraphicsExtractor graphics,
            Minecraft client,
            List<Module> enabled,
            int screenWidth
    ) {
        int y = 8;
        String title = "PRIMECLIENT";
        int titleWidth = client.font.width(title);
        graphics.fill(screenWidth - titleWidth - 18, y - 3, screenWidth - 6, y + 15, NAVY);
        graphics.fill(screenWidth - 8, y - 3, screenWidth - 6, y + 15, BLUE);
        graphics.fill(screenWidth - 6, y - 3, screenWidth - 4, y + 15, ROYAL_BLUE);
        graphics.text(client.font, title, screenWidth - titleWidth - 14, y, LIGHT_BLUE, true);
        y += 21;

        for (Module module : enabled) {
            String suffix = module.suffix();
            String label = suffix.isEmpty() ? module.name() : module.name() + " " + suffix;
            int width = client.font.width(label);
            int x = screenWidth - width - 14;
            graphics.fill(x - 4, y - 2, screenWidth - 6, y + 12, NAVY);
            graphics.fill(screenWidth - 8, y - 2, screenWidth - 6, y + 12, ROYAL_BLUE);
            graphics.text(client.font, label, x, y, 0xFFFFFFFF, true);
            y += 15;
        }
    }
}
