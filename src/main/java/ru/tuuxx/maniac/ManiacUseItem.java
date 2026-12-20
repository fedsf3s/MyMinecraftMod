package ru.tuuxx.maniac;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import net.minecraft.entity.player.PlayerEntity;

/** Small functional effects for the first playable MANIAC item set. */
public class ManiacUseItem extends Item {
    public enum Effect { FLASHLIGHT, MEDKIT, BANDAGE, NONE }
    private final Effect effect;

    public ManiacUseItem(Settings settings, Effect effect) {
        super(settings);
        this.effect = effect;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            switch (effect) {
                case FLASHLIGHT -> user.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 20 * 20, 0, false, false, true));
                case MEDKIT -> user.heal(8.0F);
                case BANDAGE -> user.heal(4.0F);
                case NONE -> { return TypedActionResult.pass(stack); }
            }
            if (!user.getAbilities().creativeMode) stack.decrement(1);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
