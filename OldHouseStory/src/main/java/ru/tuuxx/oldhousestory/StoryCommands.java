package ru.tuuxx.oldhousestory;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Comparator;
import java.util.List;

public final class StoryCommands {
    private StoryCommands() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("oldhouse")
            .then(Commands.literal("start")
                .executes(ctx -> start(ctx.getSource().getPlayerOrException())))
            .then(Commands.literal("reset")
                .executes(ctx -> reset(ctx.getSource().getPlayerOrException())))
            .then(Commands.literal("chapter")
                .then(Commands.argument("number", IntegerArgumentType.integer(1, 5))
                    .executes(ctx -> chapter(ctx.getSource().getPlayerOrException(),
                        IntegerArgumentType.getInteger(ctx, "number")))))
            .then(Commands.literal("npc")
                .then(Commands.literal("create")
                    .executes(ctx -> createNpc(ctx.getSource().getPlayerOrException())))
                .then(Commands.literal("edit")
                    .then(Commands.argument("name", StringArgumentType.greedyString())
                        .executes(ctx -> editNpc(ctx.getSource().getPlayerOrException(),
                            StringArgumentType.getString(ctx, "name")))))
                .then(Commands.literal("remove")
                    .executes(ctx -> removeNpc(ctx.getSource().getPlayerOrException())))));
    }

    private static int start(ServerPlayer player) {
        Level level = player.serverLevel();
        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, player.getServer());
        player.getServer().overworld().setDayTime(18000);
        player.getServer().overworld().setWeatherParameters(0, 12000, true, true);
        player.getServer().getPlayerList().broadcastSystemMessage(
            Component.literal("§8[§4OldHouseStory§8] §7Глава 1: §fТы просыпаешься возле старого дома. Найди вход и выясни, кто оставил записку."),
            false);
        player.sendSystemMessage(Component.literal("§aСюжет запущен. Используй /oldhouse chapter 1–5 для выбора главы."));
        return 1;
    }

    private static int reset(ServerPlayer player) {
        player.getServer().overworld().getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(true, player.getServer());
        player.getServer().overworld().setWeatherParameters(0, 0, false, false);
        player.sendSystemMessage(Component.literal("§aНастройки сюжета сброшены."));
        return 1;
    }

    private static int chapter(ServerPlayer player, int number) {
        String[] names = {
            "Пробуждение", "Запертая дверь", "Шёпот на чердаке", "Подвал", "Последняя запись"
        };
        player.sendSystemMessage(Component.literal("§8[§4OldHouseStory§8] §6Глава " + number + ": §f" + names[number - 1]));
        String[] hints = {
            "Осмотрись вокруг старого дома.",
            "Найди способ открыть запертую дверь.",
            "Поднимись на чердак и проверь источник шума.",
            "Спустись в подвал. Не выключай фонарь.",
            "Найди последнюю запись и выберись из дома."
        };
        player.sendSystemMessage(Component.literal("§7Задание: " + hints[number - 1]));
        return 1;
    }

    private static int createNpc(ServerPlayer player) {
        Level level = player.level();
        BlockPos pos = player.blockPosition().relative(player.getDirection(), 2);
        Villager npc = EntityType.VILLAGER.create(level);
        if (npc == null) {
            player.sendSystemMessage(Component.literal("§cНе удалось создать NPC."));
            return 0;
        }
        npc.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYRot(), 0);
        npc.addTag("oldhousestory_npc");
        npc.setCustomName(Component.literal("Старик"));
        npc.setCustomNameVisible(true);
        npc.setPersistenceRequired();
        level.addFreshEntity(npc);
        player.sendSystemMessage(Component.literal("§aNPC «Старик» создан перед тобой. Изменить имя: /oldhouse npc edit <имя>"));
        return 1;
    }

    private static int editNpc(ServerPlayer player, String name) {
        List<Villager> npcs = player.serverLevel().getEntitiesOfClass(Villager.class,
            player.getBoundingBox().inflate(8), e -> e.getTags().contains("oldhousestory_npc"));
        Villager npc = npcs.stream().min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
        if (npc == null) {
            player.sendSystemMessage(Component.literal("§cРядом нет NPC OldHouseStory. Создай его: /oldhouse npc create"));
            return 0;
        }
        npc.setCustomName(Component.literal(name));
        npc.setCustomNameVisible(true);
        player.sendSystemMessage(Component.literal("§aИмя NPC изменено на: " + name));
        return 1;
    }

    private static int removeNpc(ServerPlayer player) {
        List<Villager> npcs = player.serverLevel().getEntitiesOfClass(Villager.class,
            player.getBoundingBox().inflate(8), e -> e.getTags().contains("oldhousestory_npc"));
        Villager npc = npcs.stream().min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
        if (npc == null) {
            player.sendSystemMessage(Component.literal("§cРядом нет NPC OldHouseStory."));
            return 0;
        }
        npc.discard();
        player.sendSystemMessage(Component.literal("§aБлижайший NPC удалён."));
        return 1;
    }
}