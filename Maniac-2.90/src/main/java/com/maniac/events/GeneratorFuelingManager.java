package com.maniac.events;

import com.maniac.block.GeneratorBlock;
import com.maniac.item.FuelCanItem;
import com.maniac.registry.ModBlocks;
import com.maniac.registry.ModItems;
import com.maniac.world.GeneratorProgressData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = "maniac")
public final class GeneratorFuelingManager {
    private static final int FILL_TICKS = 20 * 60;
    private static final Map<UUID, Task> TASKS = new HashMap<>();

    public static void start(ServerPlayer player, BlockPos pos) {
        if (!(player.level() instanceof ServerLevel level)) return;
        if (!level.getBlockState(pos).is(ModBlocks.GENERATOR.get())) return;
        if (TASKS.containsKey(player.getUUID())) {
            player.displayClientMessage(Component.literal("Ты уже заправляешь генератор."), true);
            return;
        }
        ItemStack can = findCan(player);
        if (can.isEmpty() || FuelCanItem.getFuelPercent(can) <= 0) {
            player.displayClientMessage(Component.literal("Нужна канистра с топливом."), true);
            return;
        }
        int current = GeneratorProgressData.get(level).getFuelPercent(level, pos);
        if (current >= 100) {
            player.displayClientMessage(Component.literal("Генератор уже заправлен."), true);
            return;
        }
        ServerBossEvent bar = new ServerBossEvent(Component.literal("Заправка генератора — 0%"),
                BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
        bar.addPlayer(player);
        TASKS.put(player.getUUID(), new Task(pos.immutable(), level, bar, current,
                FuelCanItem.getFuelPercent(can), 0));
        player.displayClientMessage(Component.literal("Заправка началась. Не отходи от генератора и держи канистру."), false);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        Task task = TASKS.get(player.getUUID());
        if (task == null) return;
        if (player.level() != task.level || player.distanceToSqr(
                task.pos.getX() + .5, task.pos.getY() + .5, task.pos.getZ() + .5) > 16.0
                || !isHoldingCan(player)) {
            stop(player, task, "Заправка прервана.");
            return;
        }
        if (!task.level.getBlockState(task.pos).is(ModBlocks.GENERATOR.get())) {
            stop(player, task, "Генератор больше не найден.");
            return;
        }
        task.elapsed++;
        int ticksNeeded = Math.max(1, FILL_TICKS * task.canPercent / 100);
        float progress = Math.min(1.0F, (float) task.elapsed / ticksNeeded);
        int percent = Math.min(100 - task.startPercent,
                Math.round((100 - task.startPercent) * progress));
        task.bar.setProgress(progress);
        task.bar.setName(Component.literal("Заправка генератора — " + Math.round(progress * 100) + "%"));
        if (player.tickCount % 10 == 0) {
            player.displayClientMessage(Component.literal("Заправка: " + Math.round(progress * 100) + "%"), true);
        }
        if (task.elapsed >= ticksNeeded) {
            GeneratorProgressData.get(task.level).addFuelPercent(task.level, task.pos, percent);
            ItemStack can = findCan(player);
            if (!can.isEmpty()) {
                FuelCanItem.setFuelPercent(can, 0);
                if (can.getCount() == 1) can.shrink(1);
            }
            if (task.startPercent + percent >= 100) {
                var state = task.level.getBlockState(task.pos);
                task.level.setBlock(task.pos, state.setValue(GeneratorBlock.FUELED, true), 3);
            }
            stop(player, task, "Канистра опустела. Заправка завершена: "
                    + (task.startPercent + percent) + "%.");
        }
    }

    private static boolean isHoldingCan(ServerPlayer player) {
        return player.getMainHandItem().is(ModItems.FUEL_CAN.get())
                || player.getOffhandItem().is(ModItems.FUEL_CAN.get());
    }

    private static ItemStack findCan(ServerPlayer player) {
        if (player.getMainHandItem().is(ModItems.FUEL_CAN.get())) return player.getMainHandItem();
        if (player.getOffhandItem().is(ModItems.FUEL_CAN.get())) return player.getOffhandItem();
        return ItemStack.EMPTY;
    }

    private static void stop(ServerPlayer player, Task task, String message) {
        task.bar.removeAllPlayers();
        TASKS.remove(player.getUUID());
        player.displayClientMessage(Component.literal(message), false);
    }

    private static final class Task {
        final BlockPos pos;
        final ServerLevel level;
        final ServerBossEvent bar;
        final int startPercent;
        final int canPercent;
        int elapsed;
        Task(BlockPos pos, ServerLevel level, ServerBossEvent bar, int startPercent, int canPercent, int elapsed) {
            this.pos = pos; this.level = level; this.bar = bar;
            this.startPercent = startPercent; this.canPercent = canPercent; this.elapsed = elapsed;
        }
    }
    private GeneratorFuelingManager() {}
}
