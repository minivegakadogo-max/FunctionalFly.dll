package com.ejemplo.atmospherebase.gui;

import com.ejemplo.atmospherebase.PrimeClient;
import com.ejemplo.atmospherebase.module.Module;
import com.ejemplo.atmospherebase.module.ModuleManager;
import com.ejemplo.atmospherebase.module.modules.CoordinatesModule;
import com.ejemplo.atmospherebase.module.modules.HudModule;
import com.ejemplo.atmospherebase.module.modules.SessionStatsModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;
import java.util.Locale;

public final class HudRenderer {
    private static final int BLUE = 0xFF399BFF;
    private static final int CYAN = 0xFF65D7FF;

    private HudRenderer() {}

    public static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.gui.hud.isHidden()) return;

        ModuleManager manager = PrimeClient.getInstance().modules();
        int screenWidth = graphics.guiWidth();
        int screenHeight = graphics.guiHeight();

        if (manager.isEnabled(HudModule.class)) {
            renderArrayList(graphics, client, manager.getEnabledModules(), screenWidth);
        }

        if (manager.isEnabled(CoordinatesModule.class)) {
            String coordinates = String.format(Locale.ROOT, "XYZ  %.1f  /  %.1f  /  %.1f",
                client.player.getX(), client.player.getY(), client.player.getZ());
            int y = screenHeight - 22;
            int width = client.font.width(coordinates);
            graphics.fill(6, y - 4, width + 18, y + 13, 0xB80B1728);
            graphics.fill(6, y - 4, 9, y + 13, BLUE);
            graphics.text(client.font, coordinates, 15, y, 0xFFFFFFFF, true);
        }

        if (manager.isEnabled(SessionStatsModule.class)) {
            long elapsed = Math.max(0L, (System.currentTimeMillis() - PrimeClient.getInstance().startedAt()) / 1000L);
            String timer = String.format(Locale.ROOT, "SESSION  %02d:%02d:%02d",
                elapsed / 3600, (elapsed % 3600) / 60, elapsed % 60);
            int width = client.font.width(timer);
            int x = screenWidth - width - 18;
            graphics.fill(x - 6, 6, screenWidth - 6, 25, 0xB80B1728);
            graphics.fill(x - 6, 6, x - 3, 25, CYAN);
            graphics.text(client.font, timer, x, 12, 0xFFFFFFFF, true);
        }
    }

    private static void renderArrayList(GuiGraphicsExtractor graphics, Minecraft client,
                                        List<Module> enabled, int screenWidth) {
        int y = 8;
        String title = "PRIMECLIENT";
        int titleWidth = client.font.width(title);
        graphics.fill(screenWidth - titleWidth - 22, y - 3, screenWidth - 6, y + 16, 0xE00B1728);
        graphics.fill(screenWidth - 9, y - 3, screenWidth - 6, y + 16, BLUE);
        graphics.text(client.font, title, screenWidth - titleWidth - 17, y, CYAN, true);
        y += 22;

        for (Module module : enabled) {
            String name = module.name();
            int width = client.font.width(name);
            int x = screenWidth - width - 17;
            graphics.fill(x - 5, y - 2, screenWidth - 6, y + 13, 0xA80B1728);
            graphics.fill(screenWidth - 9, y - 2, screenWidth - 6, y + 13, BLUE);
            graphics.text(client.font, name, x, y, 0xFFFFFFFF, true);
            y += 17;
        }
    }
}
