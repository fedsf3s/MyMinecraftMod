package ru.narsultan.stream;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.commands.Commands;

import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicLong;

public final class NarSultanStream implements ModInitializer {
    private static final StreamConfig CONFIG = StreamConfig.load(Path.of("config", "narsultan-stream.properties"));
    private static final AtomicLong LAST_EVENT = new AtomicLong(0);
    private static MinecraftServer server;
    private static TwitchChat twitch;

    @Override public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(s -> {
            server = s;
            if (CONFIG.enabled && !CONFIG.channel.isBlank() && !CONFIG.oauth.isBlank()) {
                twitch = new TwitchChat(CONFIG, message -> s.execute(() -> handleChat(message)));
                twitch.connect();
            }
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(s -> { if (twitch != null) twitch.close(); server = null; });
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
            dispatcher.register(Commands.literal("narsultanstream")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("status").executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> Component.literal("NAR SULTAN STREAM: " + (twitch != null && twitch.isConnected() ? "Twitch connected" : "offline") + "; channel=" + CONFIG.channel), false);
                    return 1;
                }))
                .then(Commands.literal("reload").executes(ctx -> {
                    CONFIG.reload(); ctx.getSource().sendSuccess(() -> Component.literal("NAR SULTAN STREAM config reloaded. Restart server to reconnect Twitch."), false); return 1;
                }))));
    }

    private static void handleChat(String raw) {
        if (server == null || !CONFIG.enabled) return;
        String message = raw.trim().toLowerCase();
        if (!CONFIG.allowedCommands.contains(message)) return;
        long now = System.currentTimeMillis();
        long previous = LAST_EVENT.get();
        if (now - previous < CONFIG.cooldownSeconds * 1000L || !LAST_EVENT.compareAndSet(previous, now)) return;
        ServerPlayer target = server.getPlayerList().getPlayers().stream()
            .filter(p -> p.isAlive())
            .min((a, b) -> Double.compare(a.distanceToSqr(CONFIG.centerX, CONFIG.centerY, CONFIG.centerZ), b.distanceToSqr(CONFIG.centerX, CONFIG.centerY, CONFIG.centerZ)))
            .orElse(null);
        if (target == null) return;
        switch (message) {
            case "!яблоко" -> target.getInventory().add(net.minecraft.world.item.Items.APPLE.getDefaultInstance());
            case "!еда" -> target.getInventory().add(net.minecraft.world.item.Items.BREAD.getDefaultInstance());
            case "!наковальня" -> {
                if (!CONFIG.enableAnvil) return;
                FallingBlockEntity anvil = FallingBlockEntity.fall(server.overworld(), target.getX(), target.getY() + CONFIG.anvilHeight, target.getZ(), Blocks.ANVIL.defaultBlockState());
                anvil.setHurtsEntities(2.0F, 20);
            }
            default -> { return; }
        }
        target.displayClientMessage(Component.literal("§6[NAR SULTAN STREAM] §fСобытие от Twitch: " + message), false);
    }
}
