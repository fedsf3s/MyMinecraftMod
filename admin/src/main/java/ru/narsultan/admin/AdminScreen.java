package ru.narsultan.admin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public final class AdminScreen extends Screen {
    private TextFieldWidget playerName;
    private TextFieldWidget reason;

    public AdminScreen() {
        super(Text.literal("NAR SULTAN ADMIN"));
    }

    @Override
    protected void init() {
        int panelWidth = 340;
        int left = (width - panelWidth) / 2;
        int top = Math.max(28, (height - 300) / 2);
        int half = 148;

        playerName = new TextFieldWidget(textRenderer, left + 16, top + 55, panelWidth - 32, 20,
                Text.literal("Ник игрока"));
        playerName.setMaxLength(16);
        playerName.setPlaceholder(Text.literal("Ник игрока"));
        addDrawableChild(playerName);

        reason = new TextFieldWidget(textRenderer, left + 16, top + 82, panelWidth - 32, 20,
                Text.literal("Причина"));
        reason.setMaxLength(100);
        reason.setPlaceholder(Text.literal("Причина (необязательно)"));
        addDrawableChild(reason);

        addDrawableChild(button("Невидимость: ВКЛ", left + 16, top + 116, half, () ->
                command("effect give @s minecraft:invisibility 999999 0 true")));
        addDrawableChild(button("Невидимость: ВЫКЛ", left + 176, top + 116, half, () ->
                command("effect clear @s minecraft:invisibility")));

        addDrawableChild(button("Скрыть ник", left + 16, top + 148, half, () -> {
            command("team add ns_admin_hidden");
            command("team modify ns_admin_hidden nametagVisibility never");
            command("team join ns_admin_hidden @s");
        }));
        addDrawableChild(button("Показать ник", left + 176, top + 148, half, () ->
                command("team leave @s")));

        addDrawableChild(button("Телепорт к игроку", left + 16, top + 180, half, () -> {
            String name = target();
            if (!name.isBlank()) command("tp @s " + name);
        }));
        addDrawableChild(button("Креатив", left + 176, top + 180, half, () ->
                command("gamemode creative @s")));

        addDrawableChild(button("BAN", left + 16, top + 212, half, () -> {
            String name = target();
            if (!name.isBlank()) command("ban " + name + " " + safeReason());
        }));
        addDrawableChild(button("KICK", left + 176, top + 212, half, () -> {
            String name = target();
            if (!name.isBlank()) command("kick " + name + " " + safeReason());
        }));

        addDrawableChild(button("Выдать яблоки", left + 16, top + 244, half, () ->
                command("give @s minecraft:golden_apple 16")));
        addDrawableChild(button("Выживание", left + 176, top + 244, half, () ->
                command("gamemode survival @s")));

        addDrawableChild(button("Закрыть", left + 16, top + 276, panelWidth - 32, this::close));
    }

    private ButtonWidget button(String label, int x, int y, int w, Runnable action) {
        return ButtonWidget.builder(Text.literal(label), b -> action.run())
                .dimensions(x, y, w, 24)
                .build();
    }

    private String target() {
        return playerName == null ? "" : playerName.getText().trim();
    }

    private String safeReason() {
        String value = reason == null ? "" : reason.getText().trim();
        if (value.isBlank()) return "NAR SULTAN ADMIN";
        return value.replaceAll("[\\r\\n]", " ").replace(";", "");
    }

    private void command(String value) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.getNetworkHandler() != null) {
            client.getNetworkHandler().sendChatCommand(value);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int panelWidth = 340;
        int left = (width - panelWidth) / 2;
        int top = Math.max(28, (height - 300) / 2);
        context.fill(left, top, left + panelWidth, top + 310, 0xEE171717);
        context.fill(left, top, left + panelWidth, top + 4, 0xFFFF7A00);
        context.drawCenteredTextWithShadow(textRenderer, "NAR SULTAN ADMIN", width / 2, top + 16, 0xFFFF8A00);
        context.drawTextWithShadow(textRenderer, "Игрок и причина:", left + 16, top + 43, 0xFFE0E0E0);
        context.drawTextWithShadow(textRenderer, "Команды требуют OP / прав администратора.", left + 16, top + 306, 0xFFFFB36B);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
