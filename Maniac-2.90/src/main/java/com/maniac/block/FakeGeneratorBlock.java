package com.maniac.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class FakeGeneratorBlock extends Block {
    public FakeGeneratorBlock(Properties properties) { super(properties); }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                  InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && !"KILLER".equals(player.getPersistentData().getString("ManiacRole"))) {
            // Six-second stun when a survivor tries to repair/use the fake generator.
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 6, false, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 120, 0, false, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 120, 4, false, true, true));
            player.displayClientMessage(Component.literal("§cФАЛЬШИВЫЙ ГЕНЕРАТОР! Ты оглушён на 6 секунд!"), false);
            level.playSound(null, pos, SoundEvents.IRON_GOLEM_HURT, SoundSource.HOSTILE, 1.0F, 0.6F);
            level.removeBlock(pos, false);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
