package com.maniac.client;

import com.maniac.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class RoundChatScreen extends Screen {
    private EditBox message;

    public RoundChatScreen() {
        super(Component.literal("Maniac — чат раунда"));
    }

    @Override
    protected void init() {
        int center = width / 2;
        message = new EditBox(font, center - 140, height / 2 - 8, 280, 20,
                Component.literal("Сообщение"));
        message.setMaxLength(120);
        message.setHint(Component.literal("Напиши сообщение для игроков раунда..."));
        addRenderableWidget(message);
        setInitialFocus(message);
        addRenderableWidget(Button.builder(Component.literal("Отправить"), b -> send())
                .bounds(center - 70, height / 2 + 22, 140, 20).build());
    }

    private void send() {
        String text = message.getValue().strip();
        if (!text.isEmpty()) {
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.RoundChatPacket(text));
        }
        onClose();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            send();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, "ЧАТ ТЕКУЩЕГО РАУНДА", width / 2, height / 2 - 45, 0xFFFFD98A);
        graphics.drawCenteredString(font, "Сообщения увидят участники твоей комнаты — маньяк и выжившие.",
                width / 2, height / 2 - 28, 0xFFFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
