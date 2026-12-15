package com.maniac.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
            int lives = player.getPersistentData().contains("ManiacLives")
                    ? player.getPersistentData().getInt("ManiacLives") : 3;
            lives = Math.max(0, lives - 1);
            player.getPersistentData().putInt("ManiacLives", lives);
            if (lives == 0) player.getPersistentData().putString("ManiacRole", "ELIMINATED");
            player.displayClientMessage(Component.literal(
                    "Это фальшивый генератор! Потеряна жизнь. Осталось: " + lives), false);
            level.removeBlock(pos, false);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
