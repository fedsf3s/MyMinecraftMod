package com.maniac.client;

import com.maniac.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class LobbyScreen extends Screen {
    private EditBox roomName;
    private EditBox roomCode;
    private EditBox killerPlayer;

    public static String serverMessage = "Подключение к серверу...";
    public static String currentRoomCode = "";
    public static String killerChoice = "random";
    public static boolean isHost = false;
    public static String roomList = "";
    public static String members = "";

    public static void updateState(String message, String code, String choice,
                                   boolean host, String rooms, String memberNames) {
        serverMessage = message;
        currentRoomCode = code;
        killerChoice = choice;
        isHost = host;
        roomList = rooms;
        members = memberNames;
    }

    public LobbyScreen() { super(Component.literal("Maniac — Лобби")); }

    @Override
    protected void init() {
        int center = width / 2;
        roomName = new EditBox(font, center - 112, 46, 108, 20, Component.literal("Название комнаты"));
        roomName.setMaxLength(24);
        roomName.setValue("Комната Maniac");
        addRenderableWidget(roomName);

        roomCode = new EditBox(font, center - 112, 92, 100, 20, Component.literal("Код комнаты"));
        roomCode.setMaxLength(5);
        addRenderableWidget(roomCode);

        addRenderableWidget(Button.builder(Component.literal("Создать комнату"),
                b -> send("CREATE", roomName.getValue())).bounds(center + 4, 46, 108, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Войти по коду"),
                b -> send("JOIN", roomCode.getValue())).bounds(center + 4, 92, 108, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Случайный"),
                b -> send("KILLER", "random")).bounds(center - 112, 126, 72, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Монашка"),
                b -> send("KILLER", "nun")).bounds(center - 36, 126, 72, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Пеннивайз"),
                b -> send("KILLER", "pennywise")).bounds(center + 40, 126, 72, 20).build());

        killerPlayer = new EditBox(font, center - 112, 157, 145, 20, Component.literal("Ник маньяка"));
        killerPlayer.setMaxLength(16);
        killerPlayer.setHint(Component.literal("Ник игрока"));
        addRenderableWidget(killerPlayer);
        addRenderableWidget(Button.builder(Component.literal("Назначить"),
                b -> send("KILLER_PLAYER", killerPlayer.getValue())).bounds(center + 38, 157, 74, 20).build());

        addRenderableWidget(Button.builder(Component.literal("НАЧАТЬ РАУНД"),
                b -> send("START", "")).bounds(center - 112, 187, 220, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Обновить список"),
                b -> send("LIST", "")).bounds(center - 112, 217, 108, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Выйти из комнаты"),
                b -> send("LEAVE", "")).bounds(center + 4, 217, 108, 20).build());
    }

    private void send(String action, String value) {
        serverMessage = switch (action) {
            case "CREATE" -> "Отправляю запрос на создание комнаты...";
            case "JOIN" -> "Подключаюсь к комнате...";
            case "START" -> "Отправляю запрос на старт раунда...";
            case "KILLER_PLAYER" -> "Назначаю выбранного игрока...";
            default -> "Отправляю запрос...";
        };
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.LobbyActionPacket(action, value));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, "MANIAC — ЛОББИ", width / 2, 16, 0xFFE6E0D8);
        graphics.drawString(font, "Название комнаты", width / 2 - 112, 34, 0xFFFFFFFF);
        graphics.drawString(font, "Код для входа", width / 2 - 112, 80, 0xFFFFFFFF);
        graphics.drawCenteredString(font, "Тип маньяка: " + displayKiller(killerChoice),
                width / 2, 115, 0xFFFFC45B);
        graphics.drawString(font, "Ник игрока, которого назначить маньяком", width / 2 - 112, 146, 0xFFFFFFFF);
        graphics.drawString(font, serverMessage, width / 2 - 112, 246, 0xFFFFFFFF);
        if (!currentRoomCode.isEmpty()) {
            graphics.drawString(font, "Код комнаты: " + currentRoomCode, width / 2 - 112, 260, 0xFF8FE39A);
            graphics.drawString(font, "Игроки: " + members, width / 2 - 112, 274, 0xFFFFFFFF);
        }
        graphics.drawString(font, "Открытые комнаты:", width / 2 - 112, 290, 0xFFFFD98A);
        int y = 304;
        for (String line : roomList.split("\n")) {
            if (y > height - 12) break;
            graphics.drawString(font, line, width / 2 - 112, y, 0xFFFFFFFF);
            y += 11;
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private static String displayKiller(String choice) {
        return switch (choice) {
            case "nun" -> "Монашка";
            case "pennywise" -> "Пеннивайз";
            default -> "Случайный";
        };
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
