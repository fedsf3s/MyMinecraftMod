package com.maniac.client;

import com.maniac.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class KillerAdminScreen extends Screen {
    public KillerAdminScreen() { super(Component.literal("Панель маньяка")); }

    @Override
    protected void init() {
        int cx = width / 2;
        int top = height / 2 - 62;
        addRenderableWidget(Button.builder(Component.literal("1. Невидимость + скорость"),
                b -> use(0)).bounds(cx - 118, top, 236, 20).build());
        addRenderableWidget(Button.builder(Component.literal("2. Найти выживших + скример"),
                b -> use(1)).bounds(cx - 118, top + 25, 236, 20).build());
        addRenderableWidget(Button.builder(Component.literal("3. Поставить капкан"),
                b -> use(2)).bounds(cx - 118, top + 50, 236, 20).build());
        addRenderableWidget(Button.builder(Component.literal("4. Притянуть выжившего"),
                b -> use(3)).bounds(cx - 118, top + 75, 236, 20).build());
        addRenderableWidget(Button.builder(Component.literal("5. Фальшивый генератор"),
                b -> use(4)).bounds(cx - 118, top + 100, 236, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Закрыть"),
                b -> onClose()).bounds(cx - 45, top + 130, 90, 20).build());
    }

    private void use(int ability) {
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.AbilityPacket(ability));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, "ПАНЕЛЬ УПРАВЛЕНИЯ МАНЬЯКОМ", width / 2, height / 2 - 86, 0xFFFF5555);
        graphics.drawCenteredString(font, "Каждая способность перезаряжается 35 секунд", width / 2, height / 2 + 76, 0xFFFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
