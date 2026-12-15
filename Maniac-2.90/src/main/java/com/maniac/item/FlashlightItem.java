package com.maniac.item;

import com.maniac.ManiacMod;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class FlashlightItem extends Item {
    public FlashlightItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            boolean on = !player.getPersistentData().getBoolean(ManiacMod.MODID + "FlashlightOn");
            player.getPersistentData().putBoolean(ManiacMod.MODID + "FlashlightOn", on);
            player.displayClientMessage(Component.literal(on ? "Фонарик включён." : "Фонарик выключен."), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
