package ru.tuux.maniac.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class FuelCanisterItem extends Item {
    public FuelCanisterItem(Properties properties) { super(properties); }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal("Полная канистра бензина");
    }
}
