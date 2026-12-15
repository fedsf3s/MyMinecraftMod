package com.maniac.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class CrowbarItem extends Item {
    public CrowbarItem(Properties properties) { super(properties); }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 6), attacker);
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 70, 1), attacker);
        return super.hurtEnemy(stack, target, attacker);
    }
}
