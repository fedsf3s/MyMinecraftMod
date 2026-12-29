package ru.tuux.maniac.client;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.multiplayer.PlayerInfo;
import ru.tuux.maniac.network.ManiacNetwork;

public class ManiacLobbyScreen extends Screen {
    public ManiacLobbyScreen() {
        super(Component.literal("MANIAC — ЛОББИ"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        this.addRenderableWidget(Button.builder(Component.literal("▶  НАЧАТЬ ИГРУ — СЛУЧАЙНЫЙ МАНЬЯК"), b -> {
            ManiacNetwork.startRandom();
            this.onClose();
        }).bounds(center - 125, this.height - 58, 250, 24).build());
        this.addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> this.onClose())
            .bounds(center - 45, this.height - 29, 90, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        int center = this.width / 2;
        g.fill(center - 155, 35, center + 155, this.height - 65, 0xE610141D);
        g.fill(center - 155, 35, center + 155, 62, 0xFFB65A20);
        g.drawCenteredString(this.font, this.title, center, 44, 0xFFFFFFFF);
        List<PlayerInfo> players = Minecraft.getInstance().getConnection() == null
            ? List.of() : Minecraft.getInstance().getConnection().getOnlinePlayers().stream().toList();
        g.drawCenteredString(this.font, "ИГРОКИ  " + players.size() + " / 10", center, 75, 0xFFFFB36B);
        int y = 96;
        for (PlayerInfo info : players) {
            if (y > this.height - 90) break;
            boolean self = Minecraft.getInstance().player != null
                && info.getProfile().getId().equals(Minecraft.getInstance().player.getUUID());
            g.drawCenteredString(this.font, (self ? "◆ " : "• ") + info.getProfile().getName()
                + (self ? "  (это ты)" : ""), center, y, self ? 0xFFFFC078 : 0xFFE5E5E5);
            y += 18;
        }
        if (players.size() < 2) {
            g.drawCenteredString(this.font, "Нужно минимум 2 игрока, чтобы начать раунд", center, this.height - 83, 0xFFFF7777);
        } else {
            g.drawCenteredString(this.font, "Маньяк будет выбран случайно", center, this.height - 83, 0xFFB8DDAA);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
