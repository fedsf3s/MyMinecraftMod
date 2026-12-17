package com.maniac.events;

import com.maniac.ManiacMod;
import com.maniac.registry.ModEntities;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Temporary in-world bot spawner for testing MANIAC rounds.
 * Survivor bots use vanilla villager navigation/avoidance AI.
 * Killer bots use the existing Nun/Pennywise hostile AI.
 */
@Mod.EventBusSubscriber(modid = ManiacMod.MODID)
public final class BotCommandEvents {
    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("maniac")
                .then(Commands.literal("bot")
                        .then(Commands.literal("survivor")
                                .executes(ctx -> spawnSurvivor(ctx.getSource().getPlayerOrException())))
                        .then(Commands.literal("killer")
                                .executes(ctx -> spawnKiller(ctx.getSource().getPlayerOrException(), false)))
                        .then(Commands.literal("pennywise")
                                .executes(ctx -> spawnKiller(ctx.getSource().getPlayerOrException(), true)))));
    }

    private static int spawnSurvivor(ServerPlayer owner) {
        if (owner.level().isClientSide) return 0;
        Villager bot = EntityType.VILLAGER.create(owner.level());
        if (bot == null) return 0;
        bot.moveTo(owner.getX() + 1.5D, owner.getY(), owner.getZ() + 1.5D, owner.getYRot(), 0.0F);
        bot.setCustomName(Component.literal("Бот-выживший"));
        bot.setCustomNameVisible(true);
        bot.getPersistentData().putString("ManiacRole", "SURVIVOR");
        bot.getPersistentData().putBoolean("ManiacBot", true);
        owner.level().addFreshEntity(bot);
        owner.displayClientMessage(Component.literal("Создан бот-выживший. Он использует обычный ИИ жителя и избегает опасности."), false);
        return 1;
    }

    private static int spawnKiller(ServerPlayer owner, boolean pennywise) {
        Entity bot = (pennywise ? ModEntities.PENNYWISE.get() : ModEntities.NUN.get()).create(owner.level());
        if (bot == null) return 0;
        bot.moveTo(owner.getX() + 3.0D, owner.getY(), owner.getZ() + 3.0D, owner.getYRot(), 0.0F);
        bot.setCustomName(Component.literal(pennywise ? "Бот-маньяк: Пеннивайз" : "Бот-маньяк: Монашка"));
        bot.setCustomNameVisible(true);
        bot.getPersistentData().putString("ManiacRole", "KILLER");
        bot.getPersistentData().putBoolean("ManiacBot", true);
        owner.level().addFreshEntity(bot);
        owner.displayClientMessage(Component.literal("Создан бот-маньяк. Он преследует ближайших игроков."), false);
        return 1;
    }

    private BotCommandEvents() {}
}
