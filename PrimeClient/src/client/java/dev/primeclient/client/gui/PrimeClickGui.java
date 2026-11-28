package dev.primeclient.client.gui;

import dev.primeclient.client.PrimeClient;
import dev.primeclient.client.PrimeClientClient;
import dev.primeclient.client.modules.ClientModule;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PrimeClickGui extends Screen {
    private static final int PANEL_WIDTH = 250;
    private static final int PANEL_HEIGHT = 248;

    public PrimeClickGui() {
        super(Component.literal("PrimeClient"));
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int buttonX = left + 18;
        int buttonWidth = PANEL_WIDTH - 36;
        int y = top + 76;

        for (ClientModule module : PrimeClientClient.modules().all()) {
            Button toggle = Button.builder(label(module), button -> {
                module.toggle(this.minecraft);
                button.setMessage(label(module));
            }).bounds(buttonX, y, buttonWidth, 20).build();
            this.addRenderableWidget(toggle);
            y += 27;
        }

        Button close = Button.builder(Component.literal("Close"), button -> this.onClose())
                .bounds(buttonX, top + PANEL_HEIGHT - 32, buttonWidth, 20)
                .build();
        this.addRenderableWidget(close);
    }

    private static Component label(ClientModule module) {
        String state = module.enabled() ? "ON" : "OFF";
        return Component.literal(module.category() + "  /  " + module.name() + "  [" + state + "]");
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, PrimeClient.DARK);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 3, PrimeClient.BLUE);
        graphics.text(this.font, "PrimeClient", left + 18, top + 17, PrimeClient.BLUE, true);
        graphics.text(this.font, "FABRIC  /  MINECRAFT 26.3", left + 18, top + 36, 0xFFB7C7DA, true);
        graphics.fill(left + 18, top + 57, left + PANEL_WIDTH - 18, top + 58, 0xFF263B59);
        graphics.text(this.font, "MODULES", left + 18, top + 63, 0xFF9AB4D5, true);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(null);
    }
}
