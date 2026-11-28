package com.ejemplo.atmospherebase.gui;

import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import com.ejemplo.atmospherebase.module.ModuleManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class AtmosphereScreen extends Screen {
    private static final int PANEL_GAP = 7;
    private static final int HEADER_HEIGHT = 20;
    private static final int ROW_HEIGHT = 18;
    private static final int TOP = 34;
    private static final int ACCENT = 0xFF8A7CFF;
    private static final int PANEL = 0xD914141D;
    private static final int PANEL_HEADER = 0xE51A1A26;
    private final ModuleManager manager;

    public AtmosphereScreen(ModuleManager manager) {
        super(Component.literal("Atmosphere Client"));
        this.manager = manager;
    }

    private int panelWidth() {
        int available = Math.max(560, this.width - 28);
        return Math.min(160, (available - PANEL_GAP * 4) / 5);
    }

    private int startX() {
        int width = panelWidth();
        int total = width * 5 + PANEL_GAP * 4;
        return Math.max(8, (this.width - total) / 2);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.fill(0, 0, this.width, this.height, 0x65000000);
        graphics.text(this.font, "ATMOSPHERE CLIENT", 12, 10, 0xFFFFFFFF, true);
        graphics.text(this.font, "26.3  /  FABRIC", 145, 11, 0xFF9B91FF, true);
        graphics.text(this.font, "RIGHT SHIFT  ·  MODULE MENU", this.width - 190, 11, 0xFF9C9CAA, true);

        Category[] categories = Category.values();
        int width = panelWidth();
        int x0 = startX();

        for (int index = 0; index < categories.length; index++) {
            Category category = categories[index];
            int x = x0 + index * (width + PANEL_GAP);
            List<Module> modules = manager.getByCategory(category);
            int bottom = TOP + HEADER_HEIGHT + modules.size() * ROW_HEIGHT + 3;

            graphics.fill(x, TOP, x + width, bottom, PANEL);
            graphics.fill(x, TOP, x + width, TOP + HEADER_HEIGHT, PANEL_HEADER);
            graphics.fill(x, TOP + HEADER_HEIGHT - 2, x + width, TOP + HEADER_HEIGHT, ACCENT);
            graphics.text(this.font, category.icon() + "  " + category.displayName(), x + 6, TOP + 6, 0xFFF0EFF8, true);

            int rowY = TOP + HEADER_HEIGHT;
            for (Module module : modules) {
                boolean hovered = mouseX >= x && mouseX <= x + width
                        && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;
                int background = module.isEnabled()
                        ? (hovered ? 0xFF968AFF : ACCENT)
                        : (hovered ? 0xCC393747 : 0x75101016);
                graphics.fill(x + 2, rowY, x + width - 2, rowY + ROW_HEIGHT - 1, background);

                int textColor = module.isEnabled() ? 0xFFFFFFFF : 0xFFD8D7E0;
                graphics.text(this.font, module.name(), x + 7, rowY + 5, textColor, true);
                String marker = module.isEnabled() ? "−" : "+";
                int markerWidth = this.font.width(marker);
                graphics.text(this.font, marker, x + width - markerWidth - 8, rowY + 5,
                        module.isEnabled() ? 0xFFFFFFFF : 0xFF8F8D9A, true);
                rowY += ROW_HEIGHT;
            }
        }

        graphics.text(this.font, "Click a module to toggle it  ·  ESC to close", 12, this.height - 18, 0xFFB5B3C2, true);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        if (event.button() == 1) {
            Category[] categories = Category.values();
            int width = panelWidth();
            int x0 = startX();

            for (int index = 0; index < categories.length; index++) {
                int x = x0 + index * (width + PANEL_GAP);
                int rowY = TOP + HEADER_HEIGHT;
                for (Module module : manager.getByCategory(categories[index])) {
                    if (mouseX >= x + 2 && mouseX <= x + width - 2
                            && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT) {
                        module.toggle();
                        return true;
                    }
                    rowY += ROW_HEIGHT;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
