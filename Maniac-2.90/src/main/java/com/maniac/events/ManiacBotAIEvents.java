package com.maniac.events;

import com.maniac.block.GeneratorBlock;
import com.maniac.registry.ModBlocks;
import com.maniac.registry.ModItems;
import com.maniac.world.GeneratorProgressData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;

/**
 * Lightweight objective AI for survivor test bots.
 * Bots collect dropped fuel cans and generator parts, then navigate to a generator.
 */
@Mod.EventBusSubscriber(modid = "maniac")
public final class ManiacBotAIEvents {
    private static final int THINK_INTERVAL = 20;
    private static final int FUEL_TICKS = 20 * 60;

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity living = event.getEntity();
        if (!(living instanceof Villager bot) || bot.level().isClientSide
                || !(bot.level() instanceof ServerLevel level)
                || !bot.getPersistentData().getBoolean("ManiacBot")
                || !"SURVIVOR".equals(bot.getPersistentData().getString("ManiacRole"))) return;

        if (bot.tickCount % THINK_INTERVAL != 0) return;

        var data = bot.getPersistentData();
        if (!data.getBoolean("ManiacHasCan")) {
            ItemEntity can = level.getEntitiesOfClass(ItemEntity.class,
                    bot.getBoundingBox().inflate(24.0D),
                    item -> item.isAlive() && item.getItem().is(ModItems.FUEL_CAN.get())
                            && com.maniac.item.FuelCanItem.getFuelPercent(item.getItem()) > 0)
                    .stream().min(Comparator.comparingDouble(bot::distanceToSqr)).orElse(null);
            if (can != null) {
                if (bot.distanceToSqr(can) < 3.0D) {
                    ItemStack stack = can.getItem();
                    stack.shrink(1);
                    if (stack.isEmpty()) can.discard();
                    data.putBoolean("ManiacHasCan", true);
                } else {
                    bot.getNavigation().moveTo(can, 1.05D);
                }
                return;
            }
        }

        if (!data.getBoolean("ManiacHasPart")) {
            ItemEntity part = level.getEntitiesOfClass(ItemEntity.class,
                    bot.getBoundingBox().inflate(24.0D),
                    item -> item.isAlive() && item.getItem().is(ModItems.GENERATOR_PART.get()))
                    .stream().min(Comparator.comparingDouble(bot::distanceToSqr)).orElse(null);
            if (part != null) {
                if (bot.distanceToSqr(part) < 3.0D) {
                    ItemStack stack = part.getItem();
                    stack.shrink(1);
                    if (stack.isEmpty()) part.discard();
                    data.putBoolean("ManiacHasPart", true);
                } else {
                    bot.getNavigation().moveTo(part, 1.05D);
                }
                return;
            }
        }

        BlockPos target = findNearestGenerator(level, bot.blockPosition(), 18);
        if (target == null) {
            bot.getNavigation().stop();
            return;
        }

        if (bot.distanceToSqr(target.getX() + .5D, target.getY() + .5D, target.getZ() + .5D) > 5.0D) {
            bot.getNavigation().moveTo(target.getX() + .5D, target.getY(), target.getZ() + .5D, 1.0D);
            return;
        }

        if (!data.getBoolean("ManiacHasCan") || !data.getBoolean("ManiacHasPart")) {
            bot.getNavigation().stop();
            return;
        }

        int elapsed = data.getInt("ManiacGeneratorTicks") + THINK_INTERVAL;
        data.putInt("ManiacGeneratorTicks", elapsed);
        if (elapsed < FUEL_TICKS) return;

        var state = level.getBlockState(target);
        if (!state.is(ModBlocks.GENERATOR.get()) || state.getValue(GeneratorBlock.REPAIRED)) {
            data.putInt("ManiacGeneratorTicks", 0);
            return;
        }

        GeneratorProgressData.get(level).addFuelPercent(level, target, 100);
        level.setBlock(target, state.setValue(GeneratorBlock.FUELED, true)
                .setValue(GeneratorBlock.REPAIRED, true).setValue(GeneratorBlock.RUNNING, true), 3);
        data.putBoolean("ManiacHasCan", false);
        data.putBoolean("ManiacHasPart", false);
        data.putInt("ManiacGeneratorTicks", 0);
        bot.getNavigation().stop();
        GeneratorBlock.announceGeneratorProgress(level, target);
    }

    private static BlockPos findNearestGenerator(ServerLevel level, BlockPos center, int radius) {
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-radius, -4, -radius), center.offset(radius, 4, radius))) {
            if (!level.getBlockState(pos).is(ModBlocks.GENERATOR.get())) continue;
            if (level.getBlockState(pos).getValue(GeneratorBlock.REPAIRED)) continue;
            double distance = center.distSqr(pos);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = pos.immutable();
            }
        }
        return best;
    }

    private ManiacBotAIEvents() {}
}
