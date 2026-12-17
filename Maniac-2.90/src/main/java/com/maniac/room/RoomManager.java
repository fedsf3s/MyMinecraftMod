package com.maniac.room;

import com.maniac.network.ModNetwork;
import com.maniac.world.GeneratorProgressData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class RoomManager {
    private static final Map<String, Room> ROOMS = new LinkedHashMap<>();
    private static final Map<UUID, String> PLAYER_ROOMS = new LinkedHashMap<>();
    private static MinecraftServer server;

    public static void handle(ServerPlayer player, String action, String value) {
        server = player.getServer();
        switch (action) {
            case "LIST" -> sendState(player, "Комнаты сервера", findRoom(player));
            case "CREATE" -> createRoom(player, value);
            case "JOIN" -> joinRoom(player, value);
            case "KILLER" -> setKiller(player, value);
            case "KILLER_PLAYER" -> setKillerPlayer(player, value);
            case "KILLER_COUNT" -> setKillerCount(player, value);
            case "START" -> startRoom(player);
            case "LEAVE" -> {
                leaveRoom(player);
                sendState(player, "Ты вышел из комнаты.", null);
            }
            default -> sendState(player, "Неизвестное действие.", findRoom(player));
        }
    }

    private static void createRoom(ServerPlayer player, String name) {
        leaveRoom(player);
        String code = UUID.randomUUID().toString().replace("-", "").substring(0, 5).toUpperCase();
        Room room = new Room(code, name == null || name.isBlank() ? "Комната Maniac" : name.trim());
        room.host = player.getUUID();
        room.members.add(player.getUUID());
        ROOMS.put(code, room);
        PLAYER_ROOMS.put(player.getUUID(), code);
        broadcast(room, "Комната создана. Код: " + code);
    }

    private static void joinRoom(ServerPlayer player, String codeValue) {
        String code = codeValue == null ? "" : codeValue.trim().toUpperCase();
        Room room = ROOMS.get(code);
        if (room == null || room.started || room.members.size() >= 10) {
            sendState(player, "Комната не найдена, уже началась или заполнена.", findRoom(player));
            return;
        }
        leaveRoom(player);
        room.members.add(player.getUUID());
        PLAYER_ROOMS.put(player.getUUID(), room.code);
        broadcast(room, player.getGameProfile().getName() + " присоединился.");
    }

    public static boolean isInRound(ServerPlayer player) {
        Room room = findRoom(player);
        return room != null && room.started;
    }

    public static void sendRoundChat(ServerPlayer sender, String rawMessage) {
        Room room = findRoom(sender);
        if (room == null || !room.started) {
            sender.displayClientMessage(Component.literal("Чат доступен только во время раунда."), false);
            return;
        }
        String message = rawMessage == null ? "" : rawMessage.strip().replace('\n', ' ').replace('\r', ' ');
        if (message.isBlank()) return;
        if (message.length() > 120) message = message.substring(0, 120);
        String senderRole = sender.getPersistentData().getString("ManiacRole");
        if (!"KILLER".equals(senderRole) && !"SURVIVOR".equals(senderRole)) return;
        String teamLabel = "KILLER".equals(senderRole) ? "[МАНЬЯКИ]" : "[ВЫЖИВШИЕ]";
        Component chatLine = Component.literal(teamLabel + " " + sender.getGameProfile().getName() + ": " + message);
        for (UUID id : room.members) {
            ServerPlayer recipient = sender.getServer().getPlayerList().getPlayer(id);
            if (recipient != null && senderRole.equals(recipient.getPersistentData().getString("ManiacRole"))) {
                recipient.connection.send(
                        new net.minecraft.network.protocol.game.ClientboundSystemChatPacket(chatLine, false));
            }
        }
    }

    private static void setKiller(ServerPlayer player, String choice) {
        Room room = findRoom(player);
        if (room == null || !room.host.equals(player.getUUID()) || room.started) {
            sendState(player, "Выбор доступен только создателю комнаты до старта.", room);
            return;
        }
        if (!List.of("random", "nun", "pennywise").contains(choice)) {
            sendState(player, "Неизвестный тип маньяка.", room);
            return;
        }
        room.choice = choice;
        if ("random".equals(choice)) room.killerUuids.clear();
        broadcast(room, "Тип маньяка: " + displayKiller(choice));
    }

    private static void setKillerCount(ServerPlayer player, String rawCount) {
        Room room = findRoom(player);
        if (room == null || !room.host.equals(player.getUUID()) || room.started) {
            sendState(player, "Количество маньяков меняет только создатель до старта.", room);
            return;
        }
        int count;
        try { count = Integer.parseInt(rawCount); } catch (NumberFormatException ex) { count = 1; }
        room.killerCount = Math.max(1, Math.min(3, count));
        room.killerUuids.clear();
        broadcast(room, "В раунде будет маньяков: " + room.killerCount);
    }

    private static void setKillerPlayer(ServerPlayer player, String names) {
        Room room = findRoom(player);
        if (room == null || !room.host.equals(player.getUUID()) || room.started) {
            sendState(player, "Назначить маньяков может только создатель до старта.", room);
            return;
        }
        List<UUID> selected = new ArrayList<>();
        for (String wanted : (names == null ? "" : names).split(",")) {
            String trimmed = wanted.trim();
            if (trimmed.isEmpty()) continue;
            for (UUID id : room.members) {
                ServerPlayer candidate = server.getPlayerList().getPlayer(id);
                if (candidate != null && candidate.getGameProfile().getName().equalsIgnoreCase(trimmed)
                        && !selected.contains(id)) {
                    selected.add(id);
                    break;
                }
            }
        }
        if (selected.isEmpty() || selected.size() > room.killerCount) {
            sendState(player, "Укажи от 1 до " + room.killerCount + " ников через запятую.", room);
            return;
        }
        room.killerUuids.clear();
        room.killerUuids.addAll(selected);
        List<String> labels = new ArrayList<>();
        for (UUID id : selected) {
            ServerPlayer candidate = server.getPlayerList().getPlayer(id);
            if (candidate != null) labels.add(candidate.getGameProfile().getName());
        }
        broadcast(room, "Назначенные маньяки: " + String.join(", ", labels));
    }

    private static void startRoom(ServerPlayer player) {
        Room room = findRoom(player);
        if (room == null || !room.host.equals(player.getUUID()) || room.started) {
            sendState(player, "Начать раунд может только создатель комнаты.", room);
            return;
        }
        List<ServerPlayer> online = new ArrayList<>();
        for (UUID id : room.members) {
            ServerPlayer member = server.getPlayerList().getPlayer(id);
            if (member != null) online.add(member);
        }
        List<Mob> bots = new ArrayList<>();
        for (ServerPlayer member : online) {
            for (Mob mob : member.serverLevel().getEntitiesOfClass(Mob.class,
                    member.getBoundingBox().inflate(64.0D),
                    candidate -> candidate.isAlive() && candidate.getPersistentData().getBoolean("ManiacBot"))) {
                if (bots.stream().noneMatch(existing -> existing.getUUID().equals(mob.getUUID()))) bots.add(mob);
            }
        }
        if (online.isEmpty() || online.size() + bots.size() < 2) {
            sendState(player, "Для игры нужен ещё игрок или хотя бы один бот. Создай бота командой /maniac bot survivor или /maniac bot killer.", room);
            return;
        }

        long botKillers = bots.stream().filter(bot ->
                "KILLER".equals(bot.getPersistentData().getString("ManiacRole"))).count();
        long botSurvivors = bots.size() - botKillers;
        int playerKillerSlots = Math.max(0, room.killerCount - (int) botKillers);
        if (online.size() == 1) {
            if (botKillers > 0) playerKillerSlots = 0;
            else if (botSurvivors > 0) playerKillerSlots = 1;
        }
        int actualKillerCount = Math.min(playerKillerSlots, Math.max(0, online.size() - 1));
        if (online.size() == 1 && botSurvivors > 0 && botKillers == 0) actualKillerCount = 1;
        List<UUID> selectedKillers = new ArrayList<>();
        for (UUID id : room.killerUuids) {
            if (selectedKillers.size() < actualKillerCount && online.stream().anyMatch(p -> p.getUUID().equals(id))) {
                selectedKillers.add(id);
            }
        }
        List<ServerPlayer> shuffled = new ArrayList<>(online);
        java.util.Collections.shuffle(shuffled);
        for (ServerPlayer candidate : shuffled) {
            if (selectedKillers.size() >= actualKillerCount) break;
            if (!selectedKillers.contains(candidate.getUUID())) selectedKillers.add(candidate.getUUID());
        }
        long selectedBotSurvivors = bots.stream().filter(bot ->
                "SURVIVOR".equals(bot.getPersistentData().getString("ManiacRole"))).count();
        long onlineSurvivors = online.size() - selectedKillers.size();
        if (onlineSurvivors + selectedBotSurvivors < 1) {
            sendState(player, "Нужен хотя бы один выживший. Добавь бота-выжившего командой /maniac bot survivor.", room);
            return;
        }
        String killerType = room.choice.equals("random")
                ? (ThreadLocalRandom.current().nextBoolean() ? "nun" : "pennywise") : room.choice;
        room.started = true;
        GeneratorProgressData.get(server.overworld()).clearRound();

        for (ServerPlayer member : online) {
            boolean isKiller = selectedKillers.contains(member.getUUID());
            member.getPersistentData().putString("ManiacRole", isKiller ? "KILLER" : "SURVIVOR");
            member.getPersistentData().putString("ManiacKillerType", killerType);
            member.getPersistentData().putInt("ManiacLives", 3);
            member.getPersistentData().putInt("ManiacStamina", 50);
            if (!isKiller) ModNetwork.sendGeneratorCount(member, 0);
            member.displayClientMessage(Component.literal(isKiller
                    ? "Ты маньяк: " + displayKiller(killerType) + "! Способности Z / X / C / V — перезарядка 35 сек."
                    : "Ты выживший! Найди и почини 6 генераторов, затем ищи выход."), false);
            sendState(member, "Раунд начался!", room);
        }
    }

    private static String displayKiller(String choice) {
        return switch (choice) {
            case "nun" -> "Монашка";
            case "pennywise" -> "Пеннивайз";
            default -> "Случайный маньяк";
        };
    }

    private static void leaveRoom(ServerPlayer player) {
        String code = PLAYER_ROOMS.remove(player.getUUID());
        if (code == null) return;
        Room room = ROOMS.get(code);
        if (room == null) return;
        room.members.remove(player.getUUID());
        room.killerUuids.remove(player.getUUID());
        if (room.members.isEmpty()) ROOMS.remove(code);
        else {
            if (room.host.equals(player.getUUID())) room.host = room.members.get(0);
            broadcast(room, "Игрок вышел из комнаты.");
        }
    }

    private static Room findRoom(ServerPlayer player) {
        String code = PLAYER_ROOMS.get(player.getUUID());
        return code == null ? null : ROOMS.get(code);
    }

    private static String roomList() {
        StringBuilder text = new StringBuilder();
        for (Room room : ROOMS.values()) {
            if (!room.started) {
                if (text.length() > 0) text.append("\n");
                text.append(room.code).append(" — ").append(room.name)
                        .append(" (").append(room.members.size()).append("/10)");
            }
        }
        return text.toString();
    }

    private static String memberNames(Room room) {
        List<String> names = new ArrayList<>();
        for (UUID id : room.members) {
            ServerPlayer member = server.getPlayerList().getPlayer(id);
            if (member != null) names.add(member.getGameProfile().getName());
        }
        return String.join(", ", names);
    }

    private static void sendState(ServerPlayer player, String message, Room room) {
        ModNetwork.sendState(player, message, room == null ? "" : room.code,
                room == null ? "random" : room.choice,
                room != null && room.host.equals(player.getUUID()),
                roomList(), room == null ? "" : memberNames(room));
    }

    private static void broadcast(Room room, String message) {
        for (UUID id : room.members) {
            ServerPlayer member = server.getPlayerList().getPlayer(id);
            if (member != null) sendState(member, message, room);
        }
    }

    private static final class Room {
        private final String code;
        private final String name;
        private final List<UUID> members = new ArrayList<>();
        private UUID host;
        private final List<UUID> killerUuids = new ArrayList<>();
        private int killerCount = 1;
        private String choice = "random";
        private boolean started;
        private Room(String code, String name) { this.code = code; this.name = name; }
    }

    private RoomManager() {}
}
