package com.maniac.block;

import com.maniac.item.FuelCanItem;
import com.maniac.registry.ModItems;
import com.maniac.world.GeneratorProgressData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
            if (state.getValue(REPAIRED)) {
                // A repaired generator stays on for the rest of the round.
                if (!state.getValue(RUNNING)) {
                    level.setBlock(pos, state.setValue(RUNNING, true), 3);
                }
                player.displayClientMessage(Component.literal(
                        "Генератор уже работает и не выключится до конца раунда."), true);
            } else if (held.is(ModItems.FUEL_CAN.get())) {
                if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
                    com.maniac.events.GeneratorFuelingManager.start(serverPlayer, pos);
                }
                return InteractionResult.CONSUME;
                /* legacy instant-refuel path retained below for reference
                if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.CONSUME;
                int canPercent = FuelCanItem.getFuelPercent(held);
                int current = GeneratorProgressData.get(serverLevel).getFuelPercent(serverLevel, pos);
                if (current >= 100) {
                    player.displayClientMessage(Component.literal("Генератор уже заправлен на 100%."), true);
                    return InteractionResult.CONSUME;
                }
                if (canPercent <= 0) {
                    player.displayClientMessage(Component.literal("Канистра пустая. В ней 0% топлива."), true);
                    return InteractionResult.CONSUME;
                }
                int used = Math.min(25, Math.min(canPercent, 100 - current));
                int filled = GeneratorProgressData.get(serverLevel).addFuelPercent(serverLevel, pos, used);
                FuelCanItem.setFuelPercent(held, canPercent - used);
                if (filled >= 100) {
                    level.setBlock(pos, state.setValue(FUELED, true), 3);
                    player.displayClientMessage(Component.literal(
                            "Генератор заправлен: 100%! Зажми Shift и нажми ПКМ для ремонта."), true);
                } else {
                    player.displayClientMessage(Component.literal("Заправка генератора: " + filled + "% / 100%"), true);
                }
                */
            } else if (state.getValue(FUELED)) {
                player.displayClientMessage(Component.literal(
                        "Зажми Shift и нажми ПКМ, чтобы начать ремонт мини-игрой."), true);
            } else {
                player.displayClientMessage(Component.literal(
                        "Генератор пустой. Заправь его канистрой за 60 секунд."), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static void announceGeneratorProgress(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        GeneratorProgressData progress = GeneratorProgressData.get(serverLevel);
        if (!progress.markCompleted(serverLevel, pos)) return;
        int completed = Math.min(6, progress.getCompletedCount());
        int remaining = Math.max(0, 6 - completed);
        Component message = Component.literal(completed + " из 6 генераторов починено! Осталось: " + remaining);
        for (ServerPlayer online : serverLevel.getServer().getPlayerList().getPlayers()) {
            if ("SURVIVOR".equals(online.getPersistentData().getString("ManiacRole"))) {
                online.displayClientMessage(message, false);
                com.maniac.network.ModNetwork.sendGeneratorCount(online, completed);
            }
        }
    }
}