package ru.tuux.maniac.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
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
    public static final BooleanProperty WORKING = BooleanProperty.create("working");

    public GeneratorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FUELLED, false).setValue(WORKING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FUELLED, WORKING);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);

        if (!state.getValue(FUELLED) && held.is(ManiacItems.FUEL_CANISTER.get())) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(FUELLED, true), 3);
                if (!player.getAbilities().instabuild) held.shrink(1);
                player.sendSystemMessage(Component.literal("§eГенератор заправлен. Присядь и нажми ПКМ, чтобы начать ремонт."));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (player.isCrouching() && state.getValue(FUELLED) && !state.getValue(WORKING)) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(WORKING, true), 3);
                player.sendSystemMessage(Component.literal("§aГенератор запущен!"));
                level.players().forEach(p -> p.sendSystemMessage(Component.literal("§bОдин из генераторов запущен!")));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (state.getValue(WORKING)) {
            if (!level.isClientSide) player.sendSystemMessage(Component.literal("§aЭтот генератор уже работает."));
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) player.sendSystemMessage(Component.literal("§7Нужна канистра, чтобы заправить генератор."));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
