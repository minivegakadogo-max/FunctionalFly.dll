package com.ejemplo.atmospherebase.gui;

import com.ejemplo.atmospherebase.module.Module;
import com.ejemplo.atmospherebase.module.ModuleManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AtmosphereScreen extends Screen {
    private final ModuleManager manager;
    private static final int PANEL_WIDTH = 260;
    private static final int BUTTON_HEIGHT = 22;
    private static final int BUTTON_GAP = 6;

    public AtmosphereScreen(ModuleManager manager) {
        super(Component.literal("Atmosphere Client"));
        this.manager = manager;
    }

    @Override
    protected void init() {
        int totalHeight = manager.getModules().size() * (BUTTON_HEIGHT + BUTTON_GAP) + 35;
        int x = (this.width - PANEL_WIDTH) / 2;
        int y = Math.max(62, (this.height - totalHeight) / 2);

        for (Module module : manager.getModules()) {
            Button button = Button.builder(moduleLabel(module), widget -> {
                module.toggle();
                widget.setMessage(moduleLabel(module));
            }).bounds(x, y, PANEL_WIDTH, BUTTON_HEIGHT).build();
            this.addRenderableWidget(button);
            y += BUTTON_HEIGHT + BUTTON_GAP;
        }

        this.addRenderableWidget(Button.builder(Component.literal("Close"), widget -> this.onClose())
                .bounds(x, y + 2, PANEL_WIDTH, BUTTON_HEIGHT)
                .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, Component.literal("ATMOSPHERE CLIENT"), this.width / 2, 25, 0xFFE5E0FF);
        graphics.centeredText(this.font, Component.literal("Fabric  |  Minecraft 26.3"), this.width / 2, 40, 0xFFB7B2C9);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static Component moduleLabel(Module module) {
        String status = module.isEnabled() ? "ON" : "OFF";
        return Component.literal(module.name() + "  [" + status + "]");
    }
}
