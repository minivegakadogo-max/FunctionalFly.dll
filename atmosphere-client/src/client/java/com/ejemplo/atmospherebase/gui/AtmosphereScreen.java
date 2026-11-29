package com.ejemplo.atmospherebase.gui;

import com.ejemplo.atmospherebase.module.BooleanSetting;
import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import com.ejemplo.atmospherebase.module.ModuleManager;
import com.ejemplo.atmospherebase.module.ModeSetting;
import com.ejemplo.atmospherebase.module.NumberSetting;
import com.ejemplo.atmospherebase.module.Setting;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class AtmosphereScreen extends Screen {
    private static final int PANEL_GAP = 7;
    private static final int HEADER_HEIGHT = 20;
    private static final int MODULE_HEIGHT = 17;
    private static final int TOP = 40;
    private static final int PANEL = 0xE50A1E33;
    private static final int PANEL_HEADER = 0xF0143760;
    private static final int BLUE = 0xFF1989D6;
    private static final int ROYAL_BLUE = 0xFF355FC9;
    private static final int ROYAL_BLUE_HOVER = 0xFF4779E8;
    private static final int BLUE_LIGHT = 0xFF45BCFF;
    private static final int SETTINGS_BLUE = 0xE4143154;
    private static final Map<Category, PanelPosition> POSITIONS = new EnumMap<>(Category.class);

    private final ModuleManager manager;
    private static final Set<Module> expanded = new HashSet<>();
    private Category draggingCategory;
    private int dragOffsetX;
    private int dragOffsetY;
    private NumberSetting draggingNumber;
    private Module draggingNumberModule;
    private int draggingNumberPanelX;

    public AtmosphereScreen(ModuleManager manager) {
        super(Component.literal("PrimeClient"));
        this.manager = manager;
    }

    @Override
    protected void init() {
        int panelWidth = panelWidth();
        int totalWidth = panelWidth * Category.values().length + PANEL_GAP * (Category.values().length - 1);
        int start = Math.max(8, (this.width - totalWidth) / 2);
        int index = 0;

        for (Category category : Category.values()) {
            if (!POSITIONS.containsKey(category)) {
                POSITIONS.put(category, new PanelPosition(start + index * (panelWidth + PANEL_GAP), TOP));
            }
            index++;
        }
    }

    private int panelWidth() {
        int calculated = (this.width - 24 - PANEL_GAP * 4) / 5;
        return Math.max(100, Math.min(142, calculated));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.fill(0, 0, this.width, this.height, 0x85000000);
        graphics.fill(0, 0, this.width, 30, 0xE7061729);
        graphics.fill(0, 28, this.width, 30, BLUE);
        graphics.fill(0, 30, this.width, 32, ROYAL_BLUE);
        graphics.text(this.font, "PRIMECLIENT", 12, 9, 0xFFFFFFFF, true);
        graphics.text(this.font, "26.3  /  FABRIC", 116, 10, BLUE_LIGHT, true);
        graphics.text(this.font, "RIGHT SHIFT  ·  DRAG HEADERS  ·  GEAR / RIGHT CLICK = SETTINGS",
                Math.max(250, this.width - 430), 10, 0xFFB4C7D9, true);

        int panelWidth = panelWidth();
        for (Category category : Category.values()) {
            PanelPosition position = POSITIONS.get(category);
            renderPanel(graphics, category, position.x, position.y, panelWidth, mouseX, mouseY);
        }

        graphics.text(this.font, "LEFT CLICK: toggle    CLICK GEAR OR RIGHT CLICK: settings    ESC: close",
                12, this.height - 17, 0xFF9FBAD1, true);
    }

    private void renderPanel(
            GuiGraphicsExtractor graphics,
            Category category,
            int x,
            int y,
            int width,
            int mouseX,
            int mouseY
    ) {
        List<Module> modules = manager.getByCategory(category);
        int contentHeight = HEADER_HEIGHT;
        for (Module module : modules) {
            contentHeight += MODULE_HEIGHT;
            if (expanded.contains(module)) {
                for (Setting<?> setting : module.settings()) {
                    if (setting.isVisible()) {
                        contentHeight += settingHeight(setting);
                    }
                }
            }
        }

        graphics.fill(x, y, x + width, y + contentHeight + 3, PANEL);
        graphics.fill(x, y, x + width, y + HEADER_HEIGHT, PANEL_HEADER);
        graphics.fill(x, y + HEADER_HEIGHT - 3, x + width, y + HEADER_HEIGHT - 1, BLUE);
        graphics.fill(x, y + HEADER_HEIGHT - 1, x + width, y + HEADER_HEIGHT, BLUE_LIGHT);
        graphics.text(this.font, category.icon() + "  " + category.displayName(), x + 7, y + 6, 0xFFF0F7FF, true);
        graphics.text(this.font, "↕", x + width - 14, y + 5, 0xFF8FD4FF, true);

        int rowY = y + HEADER_HEIGHT;
        for (Module module : modules) {
            boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= rowY && mouseY < rowY + MODULE_HEIGHT;
            int background = module.isEnabled()
                    ? (hovered ? ROYAL_BLUE_HOVER : ROYAL_BLUE)
                    : (hovered ? 0xFF173B5A : 0xB80B1725);
            graphics.fill(x + 2, rowY, x + width - 2, rowY + MODULE_HEIGHT - 1, background);

            graphics.text(this.font, module.name(), x + 7, rowY + 4,
                    module.isEnabled() ? 0xFFFFFFFF : 0xFFD4E4F2, true);
            String state = module.isEnabled() ? "ON" : "OFF";
            int stateWidth = this.font.width(state);
            graphics.text(this.font, state, x + width - stateWidth - 25, rowY + 4,
                    module.isEnabled() ? BLUE_LIGHT : 0xFF8297AA, true);
            graphics.text(this.font, expanded.contains(module) ? "▾" : "⚙",
                    x + width - 14, rowY + 4,
                    expanded.contains(module) ? BLUE_LIGHT : 0xFFE2F4FF, true);
            rowY += MODULE_HEIGHT;

            if (expanded.contains(module)) {
                for (Setting<?> setting : module.settings()) {
                    if (!setting.isVisible()) {
                        continue;
                    }
                    int height = settingHeight(setting);
                    renderSetting(graphics, setting, x, rowY, width, height);
                    rowY += height;
                }
            }
        }
    }

    private void renderSetting(
            GuiGraphicsExtractor graphics,
            Setting<?> setting,
            int x,
            int y,
            int width,
            int height
    ) {
        graphics.fill(x + 3, y, x + width - 3, y + height - 1, SETTINGS_BLUE);
        if (setting instanceof NumberSetting number) {
            graphics.text(this.font, setting.name() + ": " + number.displayValue(),
                    x + 7, y + 2, 0xFFE5F3FF, true);
            int barLeft = x + 7;
            int barRight = x + width - 7;
            int barY = y + height - 5;
            graphics.fill(barLeft, barY, barRight, barY + 2, 0xFF07111D);
            double ratio = (number.number() - number.minimum())
                    / Math.max(0.0001, number.maximum() - number.minimum());
            int fillRight = barLeft + (int) Math.round((barRight - barLeft) * ratio);
            graphics.fill(barLeft, barY, fillRight, barY + 2, BLUE_LIGHT);
        } else if (setting instanceof BooleanSetting bool) {
            graphics.text(this.font, setting.name(), x + 7, y + 3, 0xFFE5F3FF, true);
            String value = bool.isOn() ? "ON" : "OFF";
            int valueWidth = this.font.width(value);
            graphics.text(this.font, value, x + width - valueWidth - 8, y + 3,
                    bool.isOn() ? BLUE_LIGHT : 0xFF8297AA, true);
        } else if (setting instanceof ModeSetting) {
            graphics.text(this.font, setting.name() + ": " + setting.displayValue(),
                    x + 7, y + 3, 0xFFE5F3FF, true);
        }
    }

    private int settingHeight(Setting<?> setting) {
        return setting instanceof NumberSetting ? 23 : 16;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        int width = panelWidth();

        for (Category category : Category.values()) {
            PanelPosition position = POSITIONS.get(category);
            int x = position.x;
            int y = position.y;

            if (button == InputConstants.MOUSE_BUTTON_LEFT
                    && mouseX >= x && mouseX <= x + width
                    && mouseY >= y && mouseY <= y + HEADER_HEIGHT) {
                draggingCategory = category;
                dragOffsetX = (int) mouseX - x;
                dragOffsetY = (int) mouseY - y;
                return true;
            }

            int rowY = y + HEADER_HEIGHT;
            for (Module module : manager.getByCategory(category)) {
                if (mouseX >= x + 2 && mouseX <= x + width - 2
                        && mouseY >= rowY && mouseY < rowY + MODULE_HEIGHT) {
                    boolean settingsButton = button == InputConstants.MOUSE_BUTTON_RIGHT
                            || mouseX >= x + width - 24;
                    if (settingsButton) {
                        if (!expanded.remove(module)) {
                            expanded.add(module);
                        }
                        return true;
                    }
                    if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                        module.toggle();
                        return true;
                    }
                }
                rowY += MODULE_HEIGHT;

                if (expanded.contains(module)) {
                    for (Setting<?> setting : module.settings()) {
                        if (!setting.isVisible()) {
                            continue;
                        }
                        int height = settingHeight(setting);
                        if (mouseX >= x + 3 && mouseX <= x + width - 3
                                && mouseY >= rowY && mouseY < rowY + height) {
                            handleSettingClick(setting, mouseX, x, width, button);
                            module.onSettingsChanged();
                            if (setting instanceof NumberSetting number && button == InputConstants.MOUSE_BUTTON_LEFT) {
                                draggingNumber = number;
                                draggingNumberModule = module;
                                draggingNumberPanelX = x;
                            }
                            return true;
                        }
                        rowY += height;
                    }
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void handleSettingClick(Setting<?> setting, double mouseX, int panelX, int width, int button) {
        if (setting instanceof NumberSetting number) {
            if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                setNumberFromMouse(number, mouseX, panelX, width);
            }
        } else if (setting instanceof BooleanSetting bool) {
            if (button == InputConstants.MOUSE_BUTTON_LEFT || button == InputConstants.MOUSE_BUTTON_RIGHT) {
                bool.toggle();
            }
        } else if (setting instanceof ModeSetting mode) {
            if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
                mode.decrement();
            } else if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                mode.increment();
            }
        }
    }

    private void setNumberFromMouse(NumberSetting setting, double mouseX, int panelX, int width) {
        double left = panelX + 7;
        double right = panelX + width - 7;
        double ratio = Math.max(0.0, Math.min(1.0, (mouseX - left) / Math.max(1.0, right - left)));
        setting.set(setting.minimum() + ratio * (setting.maximum() - setting.minimum()));
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && draggingCategory != null) {
            PanelPosition position = POSITIONS.get(draggingCategory);
            int width = panelWidth();
            position.x = Math.max(0, Math.min(this.width - width, (int) event.x() - dragOffsetX));
            position.y = Math.max(30, Math.min(this.height - HEADER_HEIGHT, (int) event.y() - dragOffsetY));
            return true;
        }

        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && draggingNumber != null) {
            setNumberFromMouse(draggingNumber, event.x(), draggingNumberPanelX, panelWidth());
            if (draggingNumberModule != null) {
                draggingNumberModule.onSettingsChanged();
            }
            return true;
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        draggingCategory = null;
        draggingNumber = null;
        draggingNumberModule = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_ESCAPE || event.key() == InputConstants.KEY_RSHIFT) {
            this.minecraft.gui.setScreen(null);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static final class PanelPosition {
        private int x;
        private int y;

        private PanelPosition(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
}
