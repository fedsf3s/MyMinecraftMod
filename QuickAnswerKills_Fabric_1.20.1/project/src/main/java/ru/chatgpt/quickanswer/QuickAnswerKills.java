package ru.chatgpt.quickanswer;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** Minecraft 1.20.1 / Fabric implementation using typed Fabric API callbacks. */
public final class QuickAnswerKills implements ModInitializer {
    private static final long MIN_ANSWER_MS = 5_000L;
    private static final long MAX_ANSWER_MS = 30_000L;
    private static final Map<UUID, Long> WAITING = new HashMap<>();
    private static String currentQuestion = "";

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(literal("MrTuux1")
                .then(literal("om")
                    .then(argument("question", StringArgumentType.greedyString())
                        .executes(ctx -> askQuestion(ctx.getSource(),
                            StringArgumentType.getString(ctx, "question")))))
                .then(literal("ass")
                    .then(argument("answer", StringArgumentType.greedyString())
                        .executes(ctx -> submitAnswer(ctx.getSource(),
                            StringArgumentType.getString(ctx, "answer"))))));

            dispatcher.register(literal("qa")
                .then(literal("start").executes(ctx -> startRound(ctx.getSource())))
                .then(literal("answer")
                    .then(argument("answer", StringArgumentType.greedyString())
                        .executes(ctx -> submitAnswer(ctx.getSource(),
                            StringArgumentType.getString(ctx, "answer")))))
                .then(literal("stop").executes(ctx -> stopRound(ctx.getSource())))
                .then(literal("help").executes(ctx -> showHelp(ctx.getSource()))));
        });

        ServerTickEvents.END_SERVER_TICK.register(QuickAnswerKills::onServerTick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            WAITING.clear();
            currentQuestion = "";
        });
    }

    private static int askQuestion(ServerCommandSource source, String rawQuestion) {
        String question = sanitize(rawQuestion, 250);
        if (question.isEmpty()) {
            source.sendError(Text.literal("Напиши вопрос: /MrTuux1 om <любой вопрос>"));
            return 0;
        }
        MinecraftServer server = source.getServer();
        currentQuestion = question;
        beginRound(server);
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            player.sendMessage(Text.literal("§6§lНОВЫЙ ВОПРОС!"));
            player.sendMessage(Text.literal("§e" + question));
            player.sendMessage(Text.literal("§7Не отвечай первые 5 секунд. Используй §f/MrTuux1 ass <ответ>§7."));
            player.sendMessage(Text.literal("§7На ответ даётся 30 секунд. Слишком ранний или поздний ответ убивает!"));
        }
        source.sendFeedback(() -> Text.literal("Вопрос отправлен. Игроков: " + WAITING.size()), false);
        return 1;
    }

    private static int submitAnswer(ServerCommandSource source, String rawAnswer) {
        final ServerPlayerEntity player;
        try {
            player = source.getPlayerOrThrow();
        } catch (Exception notAPlayer) {
            source.sendError(Text.literal("Эту команду может использовать только игрок."));
            return 0;
        }

        String answer = sanitize(rawAnswer, 250);
        if (answer.isEmpty()) {
            player.sendMessage(Text.literal("§cУкажи ответ: /MrTuux1 ass <ответ>"));
            return 0;
        }
        if (currentQuestion.isEmpty()) {
            player.sendMessage(Text.literal("§cСначала задай вопрос: /MrTuux1 om <вопрос>"));
            return 0;
        }

        Long startedAt = WAITING.remove(player.getUuid());
        if (startedAt == null) {
            player.sendMessage(Text.literal("§7Ты не участвуешь в текущем раунде. Подожди следующий вопрос."));
            return 0;
        }

        long elapsed = System.currentTimeMillis() - startedAt;
        if (elapsed < MIN_ANSWER_MS) {
            player.sendMessage(Text.literal("§4СЛИШКОМ БЫСТРО! Твой ответ убил тебя!"));
            player.kill();
            return 1;
        }
        if (elapsed > MAX_ANSWER_MS) {
            player.sendMessage(Text.literal("§4СЛИШКОМ ДОЛГО! Время вышло!"));
            player.kill();
            return 1;
        }

        String result = player.getName().getString() + " ответил: " + answer
            + " (" + String.format(java.util.Locale.ROOT, "%.1f", elapsed / 1000.0) + " сек.)";
        for (ServerPlayerEntity online : source.getServer().getPlayerManager().getPlayerList()) {
            online.sendMessage(Text.literal("§a" + result));
        }
        return 1;
    }

    private static int startRound(ServerCommandSource source) {
        currentQuestion = "Свободный раунд";
        beginRound(source.getServer());
        source.sendFeedback(() -> Text.literal("Раунд запущен. Игроков: " + WAITING.size()), false);
        return 1;
    }

    private static void beginRound(MinecraftServer server) {
        WAITING.clear();
        long now = System.currentTimeMillis();
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            WAITING.put(player.getUuid(), now);
            player.sendMessage(Text.literal("§c§lБЫСТРЫЙ ОТВЕТ УБИВАЕТ!"));
            player.sendMessage(Text.literal("§eНе отвечай первые 5 секунд. На ответ даётся 30 секунд."));
            player.sendMessage(Text.literal("§7Команды: /MrTuux1 om <вопрос> и /MrTuux1 ass <ответ>"));
        }
    }

    private static void onServerTick(MinecraftServer server) {
        if (WAITING.isEmpty()) return;
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<UUID, Long>> iterator = WAITING.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Long> entry = iterator.next();
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());
            if (player == null) {
                iterator.remove();
                continue;
            }
            if (now - entry.getValue() >= MAX_ANSWER_MS) {
                iterator.remove();
                player.sendMessage(Text.literal("§4ВРЕМЯ ВЫШЛО! Ты не успел ответить!"));
                player.kill();
            }
        }
    }

    private static int stopRound(ServerCommandSource source) {
        int waiting = WAITING.size();
        WAITING.clear();
        currentQuestion = "";
        for (ServerPlayerEntity player : source.getServer().getPlayerManager().getPlayerList()) {
            player.sendMessage(Text.literal("§7Раунд остановлен."));
        }
        source.sendFeedback(() -> Text.literal("Раунд остановлен. Ожидали ответа: " + waiting), false);
        return 1;
    }

    private static int showHelp(ServerCommandSource source) {
        source.sendFeedback(() -> Text.literal("/MrTuux1 om <вопрос> — задать вопрос всем игрокам"), false);
        source.sendFeedback(() -> Text.literal("/MrTuux1 ass <ответ> — ответить на вопрос"), false);
        source.sendFeedback(() -> Text.literal("/qa start — запустить свободный раунд"), false);
        source.sendFeedback(() -> Text.literal("/qa stop — остановить раунд"), false);
        return 1;
    }

    private static String sanitize(String input, int maxLength) {
        if (input == null) return "";
        String clean = input.replace("§", "").trim();
        return clean.length() > maxLength ? clean.substring(0, maxLength) : clean;
    }
}
