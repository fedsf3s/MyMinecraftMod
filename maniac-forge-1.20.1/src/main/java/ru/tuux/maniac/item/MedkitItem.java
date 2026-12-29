package ru.tuux.maniac.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.tuux.maniac.game.ManiacRound;

/** One-use survivor healing item. */
public final class MedkitItem extends Item {
    public MedkitItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer
                && "survivor".equals(ManiacRound.role(serverPlayer))
                && player.getHealth() < player.getMaxHealth()) {
            player.heal(8.0F);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            player.getCooldowns().addCooldown(this, 2 * 20);
            player.swing(hand);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
