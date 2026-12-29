package ru.tuux.maniac.game;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.tuux.maniac.ManiacMod;

@Mod.EventBusSubscriber(modid = ManiacMod.MOD_ID)
public final class ManiacCommands {
    private ManiacCommands() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        d.register(Commands.literal("maniac")
            .then(Commands.literal("start").requires(s -> s.hasPermission(2)).executes(ctx -> {
                var players = ctx.getSource().getServer().getPlayerList().getPlayers();
                if (!ManiacRound.start(players)) {
                    ctx.getSource().sendFailure(Component.literal(players.size() < 2 ? "Нужно минимум 2 игрока онлайн." : "Раунд уже запущен."));
                    return 0;
                }
                ctx.getSource().sendSuccess(() -> Component.literal("§cРаунд MANIAC начался! Маньяк выбран случайно."), true);
                return 1;
            }))
            .then(Commands.literal("stop").requires(s -> s.hasPermission(2)).executes(ctx -> {
                ManiacRound.stop(ctx.getSource().getServer().getPlayerList().getPlayers());
                ctx.getSource().sendSuccess(() -> Component.literal("Раунд остановлен."), true);
                return 1;
            }))
            .then(Commands.literal("role").executes(ctx -> {
                ServerPlayer p = ctx.getSource().getPlayerOrException();
                String role = ManiacRound.role(p);
                ctx.getSource().sendSuccess(() -> Component.literal(role.isEmpty() ? "Ты сейчас не участвуешь в раунде." : "Твоя роль: " + role), false);
                return 1;
            }))
        );
    }
}
