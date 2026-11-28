package com.giga.fly.client;

import com.giga.fly.FlyState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class FlyMenuScreen extends Screen {
    public FlyMenuScreen() {
        super(Component.literal("Giga Fly Menu"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int top = this.height / 2 - 12;

        this.addRenderableWidget(Button.builder(
                Component.literal("FLY: " + (FlyState.enabled ? "ON" : "OFF")),
                button -> {
                    FlyState.enabled = !FlyState.enabled;
                    Minecraft.getInstance().gui.setScreen(new FlyMenuScreen());
                }
        ).bounds(center - 100, top - 32, 200, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("SPEED: " + FlyState.speedLabel()),
                button -> {
                    FlyState.nextSpeedMultiplier();
                    Minecraft.getInstance().gui.setScreen(new FlyMenuScreen());
                }
        ).bounds(center - 100, top - 4, 200, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("CLOSE"),
                button -> Minecraft.getInstance().gui.setScreen(null)
        ).bounds(center - 100, top + 24, 200, 20).build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int left = this.width / 2 - 116;
        int top = this.height / 2 - 80;
        graphics.fill(0, 0, this.width, this.height, 0x99000000);
        graphics.fill(left, top, left + 232, top + 148, 0xE8101420);
        graphics.fill(left, top, left + 232, top + 2, 0xFFFFC84A);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        int top = this.height / 2 - 80;
        graphics.centeredText(this.font, Component.literal("GIGA FLY"), this.width / 2,
                top + 12, 0xFFFFD56A);
        graphics.centeredText(this.font, Component.literal("SURVIVAL FLIGHT MENU"), this.width / 2,
                top + 29, 0xFFE0E5EF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
