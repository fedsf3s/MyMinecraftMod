package ru.tuux.maniac.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class FuelCanisterItem extends Item {
    public FuelCanisterItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getOrCreateTag().getBoolean("Filled")) {
            if (!level.isClientSide) player.sendSystemMessage(Component.literal("§aКанистра уже заполнена."));
            return InteractionResultHolder.success(stack);
        }

        int coalSlot = -1;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack candidate = player.getInventory().getItem(slot);
            if (candidate.is(Items.COAL) || candidate.is(Items.CHARCOAL)) {
                coalSlot = slot;
                break;
            }
        }
        if (coalSlot < 0) {
            if (!level.isClientSide) player.sendSystemMessage(Component.literal("§cНужен уголь или древесный уголь."));
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            player.getInventory().getItem(coalSlot).shrink(1);
            stack.getOrCreateTag().putBoolean("Filled", true);
            player.sendSystemMessage(Component.literal("§eКанистра заполнена! Теперь заправь генератор."));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(stack.getOrCreateTag().getBoolean("Filled")
            ? "Заполненная канистра" : "Пустая канистра");
    }
}
