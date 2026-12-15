package com.maniac.client;

import com.maniac.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class GeneratorRepairScreen extends Screen {
    private static final int[] WIRE_COLORS = {0xFFE84949, 0xFF428BEA, 0xFFFFCF45};
    private static final String[] WIRE_NAMES = {"Красный", "Синий", "Жёлтый"};

    private final BlockPos pos;
    private final int type;
    private final int[] target;
    private final int[] current = new int[3];
    private final int token;
    private final Button[] wireButtons = new Button[3];
    private int ticks;
    private String enteredCode = "";
    private String status = "Выполни задание, чтобы починить генератор.";

    public GeneratorRepairScreen(BlockPos pos, int type, int a, int b, int c, int token) {
        super(Component.literal("Ремонт генератора"));
        this.pos = pos; this.type = type; this.target = new int[]{a, b, c}; this.token = token;
        if (type == 0) for (int i = 0; i < 3; i++) current[i] = (target[i] + 1) % 3;
        if (type == 2) { current[0] = 5; current[1] = 5; current[2] = 5; }
    }

    @Override
    protected void init() {
        int center = width / 2;
        if (type == 0) {
            for (int i = 0; i < 3; i++) {
                final int row = i;
                wireButtons[i] = addRenderableWidget(Button.builder(wireLabel(i), b -> {
                    current[row] = (current[row] + 1) % 3;
                    b.setMessage(wireLabel(row));
                }).bounds(center - 100, 82 + i * 32, 200, 22).build());
            }
        } else if (type == 1) {
            for (int digit = 1; digit <= 9; digit++) {
                final int value = digit;
                int col = (digit - 1) % 3;
                int row = (digit - 1) / 3;
                addRenderableWidget(Button.builder(Component.literal(Integer.toString(digit)),
                        b -> appendDigit(value)).bounds(center - 72 + col * 50, 83 + row * 26, 42, 23).build());
            }
            addRenderableWidget(Button.builder(Component.literal("Стереть"),
                    b -> enteredCode = "").bounds(center - 72, 163, 90, 22).build());
        } else {
            for (int i = 0; i < 3; i++) {
                final int row = i;
                addRenderableWidget(Button.builder(Component.literal("−"),
                        b -> current[row] = Math.max(0, current[row] - 1))
                        .bounds(center - 105, 83 + i * 34, 28, 22).build());
                addRenderableWidget(Button.builder(Component.literal("+"),
                        b -> current[row] = Math.min(10, current[row] + 1))
                        .bounds(center + 77, 83 + i * 34, 28, 22).build());
            }
        }
        addRenderableWidget(Button.builder(Component.literal("ПРОВЕРИТЬ / ЗАВЕРШИТЬ"),
                b -> submit()).bounds(center - 105, height - 36, 210, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Отмена"),
                b -> onClose()).bounds(center + 111, height - 36, 54, 24).build());
    }

    private Component wireLabel(int row) {
        return Component.literal(WIRE_NAMES[row] + " → контакт " + (current[row] + 1));
    }

    private void appendDigit(int value) {
        if (enteredCode.length() < 3) enteredCode += value;
    }

    private void submit() {
        int a, b, c;
        if (type == 0) {
            for (int i = 0; i < 3; i++) if (current[i] != target[i]) {
                status = "Провода перепутаны. Соедини одинаковые цвета.";
                return;
            }
            a = current[0]; b = current[1]; c = current[2];
        } else if (type == 1) {
            if (enteredCode.length() != 3) { status = "Введи все три цифры."; return; }
            a = enteredCode.charAt(0) - '0'; b = enteredCode.charAt(1) - '0'; c = enteredCode.charAt(2) - '0';
            if (a != target[0] || b != target[1] || c != target[2]) {
                status = "Неверный код. Очисти поле и попробуй снова.";
                enteredCode = "";
                return;
            }
        } else {
            for (int i = 0; i < 3; i++) if (current[i] != target[i]) {
                status = "Ползунки ещё не совпали с контрольными метками.";
                return;
            }
            a = current[0]; b = current[1]; c = current[2];
        }
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.CompleteRepairPacket(pos, type, a, b, c, token));
        status = "Проверяю ремонт на сервере...";
        onClose();
    }

    @Override public void tick() { super.tick(); ticks++; }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int center = width / 2;
        graphics.fill(center - 128, 28, center + 128, height - 18, 0xE8202026);
        graphics.fill(center - 126, 30, center + 126, height - 20, 0xCC0D0E12);
        graphics.drawCenteredString(font, "РЕМОНТ ГЕНЕРАТОРА", center, 39, 0xFFFFD66B);
        if (type == 0) {
            graphics.drawCenteredString(font, "МИНИ-ИГРА 1: ПРОВОДА", center, 57, 0xFFFFFFFF);
            graphics.drawCenteredString(font, "Подключи каждый провод к контакту своего цвета.", center, 69, 0xFFB7C7D9);
            int[] outputColors = new int[3];
            for (int i = 0; i < 3; i++) outputColors[target[i]] = WIRE_COLORS[i];
            for (int i = 0; i < 3; i++) {
                int y = 85 + i * 32;
                graphics.fill(center - 118, y + 5, center - 106, y + 17, WIRE_COLORS[i]);
                graphics.drawString(font, WIRE_NAMES[i], center - 100, y + 7, 0xFFFFFFFF);
                graphics.fill(center + 107, y + 5, center + 119, y + 17, outputColors[i]);
                graphics.drawString(font, "Контакт " + (i + 1), center + 22, y + 7, 0xFFB8C2D0);
            }
        } else if (type == 1) {
            graphics.drawCenteredString(font, "МИНИ-ИГРА 2: ЦИФРЫ", center, 57, 0xFFFFFFFF);
            graphics.drawCenteredString(font, ticks < 60
                    ? "Запомни код: " + target[0] + target[1] + target[2]
                    : "Код скрыт! Введи три цифры:", center, 72, 0xFFFFE078);
            graphics.drawCenteredString(font, "Ввод: " + (enteredCode.isEmpty() ? "___" : enteredCode),
                    center, 153, 0xFF8FE39A);
        } else {
            graphics.drawCenteredString(font, "МИНИ-ИГРА 3: ПОЛЗУНКИ", center, 57, 0xFFFFFFFF);
            graphics.drawCenteredString(font, "Поставь каждый маркер точно на зелёную метку.", center, 69, 0xFFB7C7D9);
            int[] barColors = {0xFFE34C4C, 0xFF4BCB73, 0xFF4E8DEB};
            for (int i = 0; i < 3; i++) {
                int y = 90 + i * 34, x0 = center - 65, x1 = center + 65;
                graphics.fill(x0, y + 8, x1, y + 13, 0xFF45464D);
                int targetX = x0 + (x1 - x0) * target[i] / 10;
                int currentX = x0 + (x1 - x0) * current[i] / 10;
                graphics.fill(x0, y + 8, currentX, y + 13, barColors[i]);
                graphics.fill(targetX - 2, y + 3, targetX + 3, y + 18, 0xFFB7F47B);
                graphics.fill(currentX - 3, y + 5, currentX + 4, y + 16, barColors[i]);
                graphics.drawString(font, "Канал " + (i + 1) + ": " + current[i], center - 100, y + 5, 0xFFFFFFFF);
            }
        }
        graphics.drawCenteredString(font, status, center, height - 57, 0xFFFFC1A1);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (type == 1 && keyCode >= GLFW.GLFW_KEY_0 && keyCode <= GLFW.GLFW_KEY_9) {
            appendDigit(keyCode - GLFW.GLFW_KEY_0);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override public boolean isPauseScreen() { return false; }
}