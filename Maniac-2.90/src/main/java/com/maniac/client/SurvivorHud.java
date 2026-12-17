package com.maniac.client;

import com.maniac.ManiacMod;
import com.maniac.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ManiacMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SurvivorHud {
    private static long scareUntilMillis = 0L;
    private static int completedGenerators = 0;
    public static void setGeneratorCount(int count) { completedGenerators = Math.max(0, Math.min(6, count)); }
    public static void triggerScare() { scareUntilMillis = System.currentTimeMillis() + 1100L; }
    @SubscribeEvent
    public static void register(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "maniac_survivor_hud", SurvivorHud::render);
    }

    private static void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        // The match HUD must stay hidden in the lobby and outside an active round.
        String role = mc.player.getPersistentData().getString("ManiacRole");
        if (!"KILLER".equals(role) && !"SURVIVOR".equals(role)) return;

        int lives = mc.player.getPersistentData().contains("ManiacLives")
                ? mc.player.getPersistentData().getInt("ManiacLives") : 3;
        int stamina = mc.player.getPersistentData().contains("ManiacStamina")
                ? mc.player.getPersistentData().getInt("ManiacStamina") : 50;

        if (System.currentTimeMillis() < scareUntilMillis) {
            graphics.fill(0, 0, width, height, 0xB8A00000);
            graphics.drawCenteredString(mc.font, "!!! МАНЬЯК !!!", width / 2, height / 2 - 18, 0xFFFF3333);
            graphics.drawCenteredString(mc.font, "ОН НАШЁЛ ТЕБЯ", width / 2, height / 2 + 2, 0xFFFFFFFF);
        }

        // Generator objective counter for survivors.
        if ("SURVIVOR".equals(role)) {
            graphics.drawString(mc.font,
                    "Генераторы: " + completedGenerators + "/6  Осталось: " + (6 - completedGenerators),
                    10, 54, 0xFFFFD98A, true);
        }

        // Match status: top-left corner.
        graphics.drawString(mc.font, "Жизни: " + Math.max(0, lives), 10, 10, 0xFFFFFFFF, true);
        graphics.drawString(mc.font, "Выносливость", 10, 25, 0xFFFFFFFF, true);
        int barX = 10, barY = 38, barWidth = 92;
        graphics.fill(barX, barY, barX + barWidth, barY + 7, 0xCC202020);
        int filled = (int) (barWidth * Math.max(0, Math.min(50, stamina)) / 50.0F);
        if (filled > 0) graphics.fill(barX, barY, barX + filled, barY + 7, 0xFF65C86E);
        graphics.drawString(mc.font, Math.max(0, Math.min(50, stamina)) + "/50", 108, 36, 0xFFFFFFFF, true);

        // Four survivor item slots; five killer ability slots.
        int slotSize = 22;
        int gap = 5;
        int slotCount = "KILLER".equals(role) ? 5 : 4;
        int startX = width - (slotCount * slotSize + (slotCount - 1) * gap) - 10;
        int y = height - slotSize - 12;
        if ("KILLER".equals(role)) {
            String[] keys = {"X", "B", "Z", "C", "V"};
            for (int i = 0; i < 5; i++) {
                int x = startX + i * (slotSize + gap);
                drawCircle(graphics, x, y, slotSize);
                graphics.drawCenteredString(mc.font, keys[i], x + slotSize / 2, y + 7, 0xFFFFD27A);
            }
        } else {
            Item[] quickItems = {ModItems.FLASHLIGHT.get(), ModItems.CROWBAR.get(),
                    ModItems.MEDKIT.get(), ModItems.BANDAGE.get()};
            for (int i = 0; i < quickItems.length; i++) {
                int x = startX + i * (slotSize + gap);
                drawCircle(graphics, x, y, slotSize);
                ItemStack stack = findItem(mc, quickItems[i]);
                if (!stack.isEmpty()) graphics.renderItem(stack, x + 3, y + 3);
            }
        }
    }

    private static ItemStack findItem(Minecraft mc, Item item) {
        for (ItemStack stack : mc.player.getInventory().items) {
            if (stack.is(item)) return stack;
        }
        return ItemStack.EMPTY;
    }

    private static void drawCircle(GuiGraphics graphics, int x, int y, int size) {
        int center = (size - 1) / 2;
        int outer = center * center;
        int inner = (center - 3) * (center - 3);
        for (int py = 0; py < size; py++) {
            for (int px = 0; px < size; px++) {
                int dx = px - center;
                int dy = py - center;
                int distance = dx * dx + dy * dy;
                if (distance <= outer && distance >= inner) {
                    graphics.fill(x + px, y + py, x + px + 1, y + py + 1, 0xFFE0E0E0);
                } else if (distance < inner) {
                    graphics.fill(x + px, y + py, x + px + 1, y + py + 1, 0xCC151515);
                }
            }
        }
    }

    private SurvivorHud() {}
}
