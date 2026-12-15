package com.maniac.events;

import com.maniac.block.GeneratorBlock;
import com.maniac.network.ModNetwork;
import com.maniac.registry.ModBlocks;
import com.maniac.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import java.util.concurrent.ThreadLocalRandom;

public final class GeneratorRepairHandler {
    private static final String PENDING_KEY = "ManiacRepairPending";

    public static void request(ServerPlayer player, BlockPos pos) {
        if (!(player.level() instanceof ServerLevel level) || player.distanceToSqr(
                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) > 64.0D) return;

        BlockState state = level.getBlockState(pos);
        if (!state.is(ModBlocks.GENERATOR.get()) || !state.getValue(GeneratorBlock.FUELED)
                || state.getValue(GeneratorBlock.REPAIRED)) {
            player.displayClientMessage(Component.literal("Этот генератор пока нельзя ремонтировать."), true);
            return;
        }
        if (!hasGeneratorPart(player)) {
            player.displayClientMessage(Component.literal("Нужна деталь генератора в инвентаре."), true);
            return;
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();
        int type = random.nextInt(3);
        int a, b, c;
        if (type == 0) {
            int[] p = {0, 1, 2};
            for (int i = 2; i > 0; i--) {
                int j = random.nextInt(i + 1);
                int tmp = p[i]; p[i] = p[j]; p[j] = tmp;
            }
            a = p[0]; b = p[1]; c = p[2];
        } else {
            a = random.nextInt(1, 10); b = random.nextInt(1, 10); c = random.nextInt(1, 10);
        }

        int token = random.nextInt(1, Integer.MAX_VALUE);
        CompoundTag pending = new CompoundTag();
        pending.putLong("pos", pos.asLong());
        pending.putInt("type", type);
        pending.putInt("a", a); pending.putInt("b", b); pending.putInt("c", c);
        pending.putInt("token", token);
        pending.putLong("expires", level.getGameTime() + 20L * 120L);
        player.getPersistentData().put(PENDING_KEY, pending);
        ModNetwork.sendRepairStart(player, pos, type, a, b, c, token);
    }

    public static void complete(ServerPlayer player, BlockPos pos, int type,
                                int a, int b, int c, int token) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(PENDING_KEY) || !(player.level() instanceof ServerLevel level)) {
            player.displayClientMessage(Component.literal(
                    "Попытка ремонта не найдена. Нажми Shift + ПКМ ещё раз."), true);
            return;
        }

        CompoundTag pending = data.getCompound(PENDING_KEY);
        boolean valid = pending.getLong("pos") == pos.asLong()
                && pending.getInt("type") == type
                && pending.getInt("a") == a && pending.getInt("b") == b && pending.getInt("c") == c
                && pending.getInt("token") == token
                && level.getGameTime() <= pending.getLong("expires")
                && player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;

        BlockState state = level.getBlockState(pos);
        valid = valid && state.is(ModBlocks.GENERATOR.get())
                && state.getValue(GeneratorBlock.FUELED) && !state.getValue(GeneratorBlock.REPAIRED);
        ItemStack part = findGeneratorPart(player);
        valid = valid && !part.isEmpty();
        data.remove(PENDING_KEY);

        if (!valid) {
            player.displayClientMessage(Component.literal(
                    "Ремонт не засчитан. Проверь деталь и попробуй ещё раз."), true);
            return;
        }

        part.shrink(1);
        level.setBlock(pos, state.setValue(GeneratorBlock.REPAIRED, true)
                .setValue(GeneratorBlock.RUNNING, true), 3);
        player.displayClientMessage(Component.literal("УСПЕХ! Генератор отремонтирован."), false);
        GeneratorBlock.announceGeneratorProgress(level, pos);
    }

    private static boolean hasGeneratorPart(ServerPlayer player) {
        return !findGeneratorPart(player).isEmpty();
    }

    private static ItemStack findGeneratorPart(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.GENERATOR_PART.get()) && !stack.isEmpty()) return stack;
        }
        return ItemStack.EMPTY;
    }

    private GeneratorRepairHandler() {}
}