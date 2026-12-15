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
    @SubscribeEvent
    public static void register(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "maniac_survivor_hud", SurvivorHud::render);
    }

    private static void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        int lives = mc.player.getPersistentData().contains("ManiacLives")
                ? mc.player.getPersistentData().getInt("ManiacLives") : 3;
        int stamina = mc.player.getPersistentData().contains("ManiacStamina")
                ? mc.player.getPersistentData().getInt("ManiacStamina") : 50;
        String role = mc.player.getPersistentData().getString("ManiacRole");

        graphics.drawString(mc.font, "Жизни: " + lives, width - 76, 8, 0xFFFFFFFF, true);
        graphics.fill(width - 78, 22, width - 8, 29, 0xCC202020);
        graphics.fill(width - 77, 23, width - 77 + (int)(68 * Math.max(0, Math.min(50, stamina)) / 50.0F),
                28, 0xFF65C86E);
        graphics.drawString(mc.font, "Выносливость", width - 78, 31, 0xFFFFFFFF, true);

        if ("KILLER".equals(role)) {
            String[] keys = {"Z", "X", "C", "V"};
            String[] labels = {"Капкан", "Невид.", "Рывок", "Ложн."};
            for (int i = 0; i < 4; i++) {
                int x = 8 + i * 31;
                int y = height - 37;
                drawCircle(graphics, x, y);
                graphics.drawCenteredString(mc.font, keys[i], x + 10, y + 5, 0xFFFFD27A);
                graphics.drawCenteredString(mc.font, labels[i], x + 10, y + 22, 0xFFFFFFFF);
            }
        } else {
            Item[] quickItems = {ModItems.FLASHLIGHT.get(), ModItems.CROWBAR.get(),
                    ModItems.MEDKIT.get(), ModItems.BANDAGE.get()};
            for (int i = 0; i < quickItems.length; i++) {
                int x = 8 + i * 27;
                int y = height - 31;
                drawCircle(graphics, x, y);
                ItemStack stack = findItem(mc, quickItems[i]);
                if (!stack.isEmpty()) graphics.renderItem(stack, x + 3, y + 3);
            }
        }
    }

    private static ItemStack findItem(Minecraft mc, Item item) {
        for (ItemStack stack : mc.player.getInventory().items) if (stack.is(item)) return stack;
        return ItemStack.EMPTY;
    }

    private static void drawCircle(GuiGraphics graphics, int x, int y) {
        for (int py = 0; py < 20; py++) for (int px = 0; px < 20; px++) {
            int dx = px - 9, dy = py - 9, distance = dx * dx + dy * dy;
            if (distance <= 81 && distance >= 58)
                graphics.fill(x + px, y + py, x + px + 1, y + py + 1, 0xFFB7B7B7);
            else if (distance < 58)
                graphics.fill(x + px, y + py, x + px + 1, y + py + 1, 0xAA151515);
        }
    }

    private SurvivorHud() {}
}
