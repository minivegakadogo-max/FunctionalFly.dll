package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.BooleanSetting;
import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import net.minecraft.client.Minecraft;

public final class AutoSprintModule extends Module {
    private final BooleanSetting allDirections = add(new BooleanSetting("All Directions", false));
    private final BooleanSetting allowSneak = add(new BooleanSetting("Allow Sneak", false));

    public AutoSprintModule() {
        super("Auto Sprint", "Automatically sprints while moving.", Category.MOVEMENT, false);
    }

    @Override
    public void onTick(Minecraft client) {
        if (client.player == null || client.options == null) {
            return;
        }

        boolean movingForward = client.options.keyUp.isDown();
        boolean movingAnyDirection = movingForward
                || client.options.keyDown.isDown()
                || client.options.keyLeft.isDown()
                || client.options.keyRight.isDown();
        boolean moving = allDirections.isOn() ? movingAnyDirection : movingForward;
        boolean sneakingAllowed = allowSneak.isOn() || !client.player.isShiftKeyDown();

        if (moving && sneakingAllowed) {
            client.player.setSprinting(true);
        }
    }

    @Override
    public String suffix() {
        return allDirections.isOn() ? "ALL DIR" : "FORWARD";
    }
}
