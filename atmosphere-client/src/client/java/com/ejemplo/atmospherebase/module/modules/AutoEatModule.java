package com.ejemplo.atmospherebase.module.modules;

import com.ejemplo.atmospherebase.module.Category;
import com.ejemplo.atmospherebase.module.Module;
import com.ejemplo.atmospherebase.module.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

public final class AutoEatModule extends Module {
    private final NumberSetting hungerThreshold = add(new NumberSetting("Hunger", 16.0, 1.0, 20.0, 1.0));
    private int retryDelay;

    public AutoEatModule() {
        super("AutoEat", "Selects and eats the best hotbar food below the hunger threshold.", Category.PLAYER, false);
    }

    @Override
    public void onTick(Minecraft client) {
        if (client.player == null || client.gameMode == null || client.gui.screen() != null || client.player.isUsingItem()) {
            return;
        }

        if (++retryDelay < 8) {
            return;
        }
        retryDelay = 0;

        if (client.player.getFoodData().getFoodLevel() > hungerThreshold.integer() || !client.player.canEat(false)) {
            return;
        }

        int bestSlot = -1;
        int bestNutrition = -1;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = client.player.getInventory().getItem(slot);
            FoodProperties food = stack.get(DataComponents.FOOD);
            if (food != null && food.nutrition() > bestNutrition) {
                bestNutrition = food.nutrition();
                bestSlot = slot;
            }
        }

        if (bestSlot >= 0) {
            client.player.getInventory().setSelectedSlot(bestSlot);
            client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
        }
    }

    @Override
    public String suffix() {
        return "≤ " + hungerThreshold.integer();
    }
}
