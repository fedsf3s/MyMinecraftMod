package com.maniac.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import java.util.List;

public class FuelCanItem extends Item {
    private static final String FUEL_TAG = "ManiacFuelPercent";

    public FuelCanItem(Properties properties) { super(properties); }

    public static int getFuelPercent(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().contains(FUEL_TAG)) return 100;
        return Math.max(0, Math.min(100, stack.getTag().getInt(FUEL_TAG)));
    }

    public static void setFuelPercent(ItemStack stack, int percent) {
        stack.getOrCreateTag().putInt(FUEL_TAG, Math.max(0, Math.min(100, percent)));
    }

    @Override public boolean isBarVisible(ItemStack stack) { return true; }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getFuelPercent(stack) / 100.0F);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        int percent = getFuelPercent(stack);
        int red = (100 - percent) * 220 / 100;
        int green = percent * 210 / 100;
        return (red << 16) | (green << 8) | 30;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Топливо: " + getFuelPercent(stack) + "%"));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}