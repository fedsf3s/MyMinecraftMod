package ru.tuux.maniac.network;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import ru.tuux.maniac.ManiacMod;
import ru.tuux.maniac.game.ManiacRound;

public final class ManiacNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(ManiacMod.MOD_ID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);
    private static int id = 0;

    private ManiacNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(StartRoundPacket.class, id++)
            .encoder((msg, buf) -> buf.writeBoolean(msg.random))
            .decoder(buf -> new StartRoundPacket(buf.readBoolean()))
            .consumerMainThread((msg, ctx) -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null) return;
                var players = player.server.getPlayerList().getPlayers();
                if (players.size() < 2) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§cДля начала нужно минимум 2 игрока."));
                    return;
                }
                if (ManiacRound.isActive()) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§eРаунд уже запущен."));
                    return;
                }
                if (msg.random) {
                    ServerPlayer chosen = players.get(ThreadLocalRandom.current().nextInt(players.size()));
                    ManiacRound.start(players, chosen);
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§cМаньяк выбран случайно."));
                } else {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§7Выбор игрока будет добавлен в меню следующим этапом."));
                }
            }).add();
    }

    public static void startRandom() {
        CHANNEL.sendToServer(new StartRoundPacket(true));
    }

    public record StartRoundPacket(boolean random) {}
}
