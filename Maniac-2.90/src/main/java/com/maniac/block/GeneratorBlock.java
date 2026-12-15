package com.maniac.block;

import com.maniac.registry.ModItems;
import com.maniac.world.GeneratorProgressData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class GeneratorBlock extends Block {
    public static final BooleanProperty FUELED = BooleanProperty.create("fueled");
    public static final BooleanProperty REPAIRED = BooleanProperty.create("repaired");
    public static final BooleanProperty RUNNING = BooleanProperty.create("running");

    public GeneratorBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any()
                .setValue(FUELED, false).setValue(REPAIRED, false).setValue(RUNNING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FUELED, REPAIRED, RUNNING);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                  InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (!level.isClientSide) {
            if (!state.getValue(FUELED) && held.is(ModItems.FUEL_CAN.get())) {
                if (!player.getAbilities().instabuild) held.shrink(1);
                level.setBlock(pos, state.setValue(FUELED, true), 3);
                player.displayClientMessage(Component.literal("Канистра залита. Теперь нужны детали генератора."), true);
            } else if (state.getValue(FUELED) && !state.getValue(REPAIRED)
                    && held.is(ModItems.GENERATOR_PART.get())) {
                if (!player.getAbilities().instabuild) held.shrink(1);
                level.setBlock(pos, state.setValue(REPAIRED, true).setValue(RUNNING, true), 3);
                announceGeneratorProgress(level, pos);
            } else if (state.getValue(REPAIRED)) {
                BlockState next = state.cycle(RUNNING);
                level.setBlock(pos, next, 3);
                player.displayClientMessage(Component.literal(
                        next.getValue(RUNNING) ? "Генератор работает." : "Генератор остановлен."), true);
            } else if (!state.getValue(FUELED)) {
                player.displayClientMessage(Component.literal("Генератор сломан. Сначала залейте канистру."), true);
            } else {
                player.displayClientMessage(Component.literal("Нужна деталь генератора."), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void announceGeneratorProgress(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        GeneratorProgressData progress = GeneratorProgressData.get(serverLevel);
        if (!progress.markCompleted(serverLevel, pos)) return;
        int completed = Math.min(6, progress.getCompletedCount());
        Component message = Component.literal(completed + " из 6 генераторов выполнено!");
        for (ServerPlayer online : serverLevel.getServer().getPlayerList().getPlayers()) {
            if ("SURVIVOR".equals(online.getPersistentData().getString("ManiacRole"))) {
                online.displayClientMessage(message, true);
            }
        }
    }
}
