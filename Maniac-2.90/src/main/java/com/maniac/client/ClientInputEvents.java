package com.maniac.client;

import com.maniac.ManiacMod;
import com.maniac.network.ModNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ManiacMod.MODID, value = Dist.CLIENT)
public final class ClientInputEvents {
    // TAB is reserved for vanilla's online server player list. Maniac lobby uses O.
    public static final KeyMapping OPEN_LOBBY = new KeyMapping(
            "key.maniac.open_lobby", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, "key.categories.maniac");
    public static final KeyMapping OPEN_CHAT = new KeyMapping(
            "key.maniac.open_round_chat", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_TAB, "key.categories.maniac");
    public static final KeyMapping OPEN_KILLER_PANEL = new KeyMapping(
            "key.maniac.open_killer_panel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.categories.maniac");
    public static final KeyMapping ABILITY_TRAP = new KeyMapping(
            "key.maniac.ability_trap", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, "key.categories.maniac");
    public static final KeyMapping ABILITY_INVIS = new KeyMapping(
            "key.maniac.ability_invis", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, "key.categories.maniac");
    public static final KeyMapping ABILITY_GRAB = new KeyMapping(
            "key.maniac.ability_grab", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, "key.categories.maniac");
    public static final KeyMapping ABILITY_FAKE = new KeyMapping(
            "key.maniac.ability_fake", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.maniac");
    public static final KeyMapping ABILITY_REVEAL = new KeyMapping(
            "key.maniac.ability_reveal", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, "key.categories.maniac");

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (OPEN_LOBBY.consumeClick() && mc.player != null && mc.screen == null) {
            mc.setScreen(new LobbyScreen());
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.LobbyActionPacket("LIST", ""));
        }
        if (OPEN_CHAT.consumeClick() && mc.player != null && mc.screen == null) {
            mc.setScreen(new RoundChatScreen());
        }
        if (OPEN_KILLER_PANEL.consumeClick() && mc.player != null && mc.screen == null) {
            mc.setScreen(new KillerAdminScreen());
        }
        if (mc.player != null && mc.screen == null) {
            if (ABILITY_INVIS.consumeClick()) ModNetwork.CHANNEL.sendToServer(new ModNetwork.AbilityPacket(0));
            if (ABILITY_TRAP.consumeClick()) ModNetwork.CHANNEL.sendToServer(new ModNetwork.AbilityPacket(2));
            if (ABILITY_GRAB.consumeClick()) ModNetwork.CHANNEL.sendToServer(new ModNetwork.AbilityPacket(3));
            if (ABILITY_FAKE.consumeClick()) ModNetwork.CHANNEL.sendToServer(new ModNetwork.AbilityPacket(4));
            if (ABILITY_REVEAL.consumeClick()) ModNetwork.CHANNEL.sendToServer(new ModNetwork.AbilityPacket(1));
        }
    }
    private ClientInputEvents() {}
}