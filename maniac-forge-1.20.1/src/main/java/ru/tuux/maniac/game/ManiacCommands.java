package ru.tuux.maniac.game;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.tuux.maniac.ManiacMod;
import ru.tuux.maniac.registry.ManiacItems;

@Mod.EventBusSubscriber(modid = ManiacMod.MOD_ID)
public final class ManiacCommands {
    private ManiacCommands() {}

    private static int startRandom(CommandSourceStack source) {
        var players = source.getServer().getPlayerList().getPlayers();
        if (!ManiacRound.start(players)) {
            source.sendFailure(Component.literal(players.size() < 2 ? "Нужно минимум 2 игрока онлайн." : "Раунд уже запущен."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("§cРаунд MANIAC начался! Маньяк выбран случайно."), true);
        return 1;
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        d.register(Commands.literal("maniac")
            .then(Commands.literal("start").requires(s -> s.hasPermission(2))
                .executes(ctx -> startRandom(ctx.getSource()))
                .then(Commands.literal("random").executes(ctx -> startRandom(ctx.getSource())))
                .then(Commands.literal("choose")
                    .then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {
                        var source = ctx.getSource();
                        var players = source.getServer().getPlayerList().getPlayers();
                        ServerPlayer chosen = EntityArgument.getPlayer(ctx, "player");
                        if (!ManiacRound.start(players, chosen)) {
                            source.sendFailure(Component.literal(players.size() < 2 ? "Нужно минимум 2 игрока онлайн." : "Раунд уже запущен."));
                            return 0;
                        }
                        source.sendSuccess(() -> Component.literal("§cMANIAC: выбранный маньяк — " + chosen.getGameProfile().getName()), true);
                        return 1;
                    }))))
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
            .then(Commands.literal("lobby").executes(ctx -> {
                var players = ctx.getSource().getServer().getPlayerList().getPlayers();
                ctx.getSource().sendSuccess(() -> Component.literal("§6§lMANIAC — ЛОББИ"), false);
                ctx.getSource().sendSuccess(() -> Component.literal("§7Игроков в комнате: §f" + players.size() + "§7/10"), false);
                for (ServerPlayer online : players) {
                    String role = ManiacRound.role(online);
                    String status = role.isEmpty() ? "§aОжидает" : ("killer".equals(role) ? "§cМаньяк" : "§bВыживший");
                    ctx.getSource().sendSuccess(() -> Component.literal("§f• " + online.getGameProfile().getName() + " §8— " + status), false);
                }
                ctx.getSource().sendSuccess(() -> Component.literal("§7Список показывает тебя и всех друзей, подключённых к этому серверу."), false);
                return 1;
            }))
            .then(Commands.literal("kit").executes(ctx -> {
                ServerPlayer p = ctx.getSource().getPlayerOrException();
                if (!"survivor".equals(ManiacRound.role(p))) {
                    ctx.getSource().sendFailure(Component.literal("Набор доступен только выжившим в активном раунде."));
                    return 0;
                }
                p.getInventory().add(new ItemStack(ManiacItems.CROWBAR.get()));
                p.getInventory().add(new ItemStack(ManiacItems.MEDKIT.get()));
                p.getInventory().add(new ItemStack(ManiacItems.FUEL_CANISTER.get()));
                ctx.getSource().sendSuccess(() -> Component.literal("§aТы получил лом, аптечку и канистру."), false);
                return 1;
            }))
        );
    }
}
