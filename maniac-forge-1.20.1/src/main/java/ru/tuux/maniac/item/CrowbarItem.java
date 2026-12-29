package ru.tuux.maniac.item;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import ru.tuux.maniac.game.ManiacRound;

/** Survivor tool: briefly slows the killer at close range. */
public final class CrowbarItem extends Item {
    public CrowbarItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer survivor
                && "survivor".equals(ManiacRound.role(survivor))) {
            List<ServerPlayer> nearby = level.getEntitiesOfClass(ServerPlayer.class,
                    new AABB(player.blockPosition()).inflate(3.5),
                    target -> "killer".equals(ManiacRound.role(target)));
            if (!nearby.isEmpty()) {
                nearby.get(0).addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 4));
                player.getCooldowns().addCooldown(this, 12 * 20);
                player.swing(hand);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
