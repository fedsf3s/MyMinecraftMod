package com.fedsf3s.brokengenerator.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

public class BrokenGeneratorBlock extends Block {
    public static final BooleanProperty REPAIRED = BooleanProperty.create("repaired");
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public BrokenGeneratorBlock(Properties properties) {
        super(properties);
        registerDefaultState(
                stateDefinition.any()
                        .setValue(FACING, Direction.NORTH)
                        .setValue(REPAIRED, false)
        );
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(
                FACING,
                context.getHorizontalDirection().getOpposite()
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, REPAIRED);
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit
    ) {
        if (state.getValue(REPAIRED)) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.translatable("message.broken_generator.already_repaired"),
                        true
                );
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(REPAIRED, true), 3);
            level.playSound(
                    null,
                    pos,
                    SoundEvents.ANVIL_USE,
                    SoundSource.BLOCKS,
                    0.8F,
                    1.25F
            );

            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        ParticleTypes.ELECTRIC_SPARK,
                        pos.getX() + 0.5D,
                        pos.getY() + 0.8D,
                        pos.getZ() + 0.5D,
                        18,
                        0.35D,
                        0.25D,
                        0.35D,
                        0.02D
                );
            }

            player.displayClientMessage(
                    Component.translatable("message.broken_generator.repaired"),
                    true
            );
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
