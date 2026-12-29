package ru.tuux.maniac.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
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
import ru.tuux.maniac.registry.ManiacItems;

public class GeneratorBlock extends Block {
    public static final BooleanProperty FUELLED = BooleanProperty.create("fuelled");
    public static final BooleanProperty REPAIRING = BooleanProperty.create("repairing");
    public static final BooleanProperty WORKING = BooleanProperty.create("working");

    public GeneratorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(FUELLED, false).setValue(REPAIRING, false).setValue(WORKING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FUELLED, REPAIRING, WORKING);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);

        if (!state.getValue(FUELLED) && !state.getValue(REPAIRING) && !state.getValue(WORKING)
                && held.is(ManiacItems.FUEL_CANISTER.get())
                && held.getOrCreateTag().getBoolean("Filled")) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(FUELLED, true), 3);
                if (!player.getAbilities().instabuild) held.shrink(1);
                player.sendSystemMessage(Component.literal("§eКанистра установлена. Присядь и нажми ПКМ, чтобы начать ремонт."));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (player.isCrouching() && state.getValue(FUELLED)
                && !state.getValue(REPAIRING) && !state.getValue(WORKING)) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(REPAIRING, true), 3);
                level.scheduleTick(pos, this, 2400);
                player.sendSystemMessage(Component.literal("§6Ремонт начался! Удерживайся рядом: генератор будет готов через 2 минуты."));
                level.playSound(null, pos, net.minecraft.sounds.SoundEvents.LEVER_CLICK,
                    net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.7F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (state.getValue(REPAIRING)) {
            if (!level.isClientSide) player.sendSystemMessage(Component.literal("§eГенератор ремонтируется. Осталось дождаться завершения."));
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (state.getValue(WORKING)) {
            if (!level.isClientSide) player.sendSystemMessage(Component.literal("§aЭтот генератор уже работает."));
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            player.sendSystemMessage(Component.literal("§7Сначала заполни канистру углём и заправь генератор."));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(REPAIRING)) {
            level.setBlock(pos, state.setValue(REPAIRING, false).setValue(WORKING, true), 3);
            level.playSound(null, pos, net.minecraft.sounds.SoundEvents.IRON_GOLEM_REPAIR,
                net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
            level.getEntitiesOfClass(Player.class,
                new net.minecraft.world.phys.AABB(pos).inflate(20.0D)).forEach(p ->
                    p.sendSystemMessage(Component.literal("§aГенератор отремонтирован и запущен!")));
        }
    }
}
