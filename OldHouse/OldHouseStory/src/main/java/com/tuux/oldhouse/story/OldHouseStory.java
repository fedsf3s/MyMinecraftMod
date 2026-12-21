package com.tuux.oldhouse.story;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Core story engine for the Old House adventure map. */
@Mod(OldHouseStory.MOD_ID)
public final class OldHouseStory {
    public static final String MOD_ID = "oldhousestory";

    public OldHouseStory(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
    }

    private void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("oldhouse")
            .then(Commands.literal("status")
                .executes(ctx -> {
                    ctx.getSource().sendSuccess(
                        () -> Component.literal("§6Старый дом §7— движок истории загружен. §fГлава: пролог."),
                        false
                    );
                    return Command.SINGLE_SUCCESS;
                })
            )
            .then(Commands.literal("night")
                .requires(source -> source.hasPermission(2))
                .executes(ctx -> {
                    var level = ctx.getSource().getLevel();
                    level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
                    level.setDayTime(18000L);
                    ctx.getSource().sendSuccess(() -> Component.literal("§8Время зафиксировано: вечная ночь."), true);
                    return Command.SINGLE_SUCCESS;
                })
            )
            .then(Commands.literal("start")
                .requires(source -> source.hasPermission(2))
                .executes(ctx -> {
                    var server = ctx.getSource().getServer();
                    for (var level : server.getAllLevels()) {
                        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
                        level.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, server);
                        level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
                        level.setDayTime(18000L);
                        level.setWeatherParameters(0, 0, false, false);
                    }
                    ctx.getSource().sendSuccess(
                        () -> Component.literal("§6Старый дом §7— подготовка истории включена. Вечная ночь, ясная погода, естественный спавн мобов отключён."),
                        true
                    );
                    return Command.SINGLE_SUCCESS;
                })
            )
            .then(Commands.literal("chapter")
                .then(Commands.argument("number", IntegerArgumentType.integer(0, 6))
                    .requires(source -> source.hasPermission(2))
                    .executes(ctx -> {
                        int chapter = IntegerArgumentType.getInteger(ctx, "number");
                        ctx.getSource().sendSuccess(
                            () -> Component.literal("§6Старый дом §7— выбран номер главы " + chapter + ". Система глав будет подключена к редактору сюжета."),
                            false
                        );
                        return Command.SINGLE_SUCCESS;
                    })
                )
            )
        );
    }
}
