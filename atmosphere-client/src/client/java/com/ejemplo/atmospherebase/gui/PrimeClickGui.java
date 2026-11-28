package com.ejemplo.atmospherebase.gui;

import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import com.ejemplo.atmospherebase.module.ModuleManager;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class PrimeClickGui extends Screen {
    private static final int CYAN = 0xFF65D7FF;
    private static final int PANEL = 0xF00B1221;
    private static final int CARD = 0xF0142238;
    private static final int MUTED = 0xFF91A9C6;

    private final ModuleManager manager;
    private Category selected = Category.MOVEMENT;

    public PrimeClickGui(ModuleManager manager) {
        super(Component.literal("PrimeClient"));
        this.manager = manager;
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        int panelWidth = Math.min(700, this.width - 24);
        int panelHeight = Math.min(430, this.height - 24);
        int x = (this.width - panelWidth) / 2;
        int y = (this.height - panelHeight) / 2;

        graphics.fill(0, 0, this.width, this.height, 0xA6000714);
        graphics.fill(x, y, x + panelWidth, y + panelHeight, PANEL);
        graphics.fill(x, y, x + panelWidth, y + 3, 0xFF399BFF);
        graphics.fill(x, y + 3, x + panelWidth, y + 76, 0xFF101E34);
        graphics.fill(x, y + 76, x + panelWidth, y + 77, 0xFF243B59);

        graphics.text(this.font, "PRIME", x + 24, y + 18, 0xFFFFFFFF, true);
        graphics.text(this.font, "CLIENT", x + 85, y + 18, CYAN, true);
        graphics.text(this.font, "FABRIC  /  MINECRAFT 26.3", x + 24, y + 43, MUTED, true);
        graphics.text(this.font, "RIGHT SHIFT  ·  CLOSE", x + panelWidth - 174, y + 27, MUTED, true);

        int tabX = x + 22;
        int tabY = y + 88;
        for (Category category : Category.values()) {
            int tabWidth = 112;
            boolean active = category == selected;
            graphics.fill(tabX, tabY, tabX + tabWidth, tabY + 27,
                active ? 0xFF174A78 : 0xFF13243A);
            if (active) graphics.fill(tabX, tabY + 24, tabX + tabWidth, tabY + 27, CYAN);
            graphics.text(this.font, category.displayName(), tabX + 13, tabY + 8,
                active ? 0xFFFFFFFF : MUTED, true);
            tabX += tabWidth + 9;
        }

        graphics.text(this.font, selected.displayName().toUpperCase() + " MODULES",
            x + 24, y + 132, CYAN, true);
        List<Module> modules = manager.inCategory(selected);
        int cardWidth = (panelWidth - 56) / 2;
        int cardHeight = 65;
        int startY = y + 155;

        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int column = i % 2;
            int row = i / 2;
            int cardX = x + 20 + column * (cardWidth + 12);
            int cardY = startY + row * (cardHeight + 10);
            boolean enabled = module.isEnabled();
            graphics.fill(cardX, cardY, cardX + cardWidth, cardY + cardHeight,
                enabled ? 0xF0183454 : CARD);
            graphics.fill(cardX, cardY, cardX + 3, cardY + cardHeight,
                enabled ? CYAN : 0xFF304764);
            graphics.text(this.font, module.name(), cardX + 14, cardY + 12, 0xFFFFFFFF, true);
            graphics.text(this.font, fit(module.description(), 37), cardX + 14, cardY + 34, MUTED, true);
            int pillX = cardX + cardWidth - 56;
            graphics.fill(pillX, cardY + 10, pillX + 44, cardY + 27,
                enabled ? 0xFF126E9C : 0xFF26384F);
            graphics.text(this.font, enabled ? "ON" : "OFF", pillX + 12, cardY + 14,
                enabled ? 0xFFFFFFFF : MUTED, true);
        }

        int footerY = y + panelHeight - 27;
        graphics.fill(x + 18, footerY - 7, x + panelWidth - 18, footerY - 6, 0xFF243B59);
        graphics.text(this.font, "PRIMECLIENT", x + 23, footerY, CYAN, true);
        graphics.text(this.font, "CLICK A MODULE TO TOGGLE", x + panelWidth - 204, footerY, MUTED, true);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);

        int panelWidth = Math.min(700, this.width - 24);
        int panelHeight = Math.min(430, this.height - 24);
        int x = (this.width - panelWidth) / 2;
        int y = (this.height - panelHeight) / 2;
        double mx = event.x();
        double my = event.y();

        int tabX = x + 22;
        int tabY = y + 88;
        for (Category category : Category.values()) {
            if (mx >= tabX && mx <= tabX + 112 && my >= tabY && my <= tabY + 27) {
                selected = category;
                return true;
            }
            tabX += 121;
        }

        int cardWidth = (panelWidth - 56) / 2;
        int cardHeight = 65;
        int startY = y + 155;
        List<Module> modules = manager.inCategory(selected);
        for (int i = 0; i < modules.size(); i++) {
            int column = i % 2;
            int row = i / 2;
            int cardX = x + 20 + column * (cardWidth + 12);
            int cardY = startY + row * (cardHeight + 10);
            if (mx >= cardX && mx <= cardX + cardWidth && my >= cardY && my <= cardY + cardHeight) {
                modules.get(i).toggle();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_RSHIFT) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    private static String fit(String value, int maxLength) {
        if (value.length() <= maxLength) return value;
        return value.substring(0, maxLength - 1) + "…";
    }
}
