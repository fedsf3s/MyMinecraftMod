package com.maniac.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BearTrapBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 3, 15);

    public BearTrapBlock(Properties properties) { super(properties); }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && entity instanceof Player player
                && !player.isCreative() && !player.isSpectator()
                && !"KILLER".equals(player.getPersistentData().getString("ManiacRole"))) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 4));
            player.hurt(level.damageSources().generic(), 2.0F);
            player.displayClientMessage(Component.literal("Ты попал в капкан!"), true);
            level.removeBlock(pos, false);
        }
        super.entityInside(state, level, pos, entity);
    }
}
