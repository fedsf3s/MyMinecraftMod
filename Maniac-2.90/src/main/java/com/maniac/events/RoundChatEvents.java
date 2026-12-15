package com.maniac.events;

import com.maniac.ManiacMod;
import com.maniac.room.RoomManager;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ManiacMod.MODID)
public final class RoundChatEvents {
    @SubscribeEvent
    public static void onServerChat(ServerChatEvent event) {
        if (RoomManager.isInRound(event.getPlayer())) {
            event.setCanceled(true);
            event.getPlayer().displayClientMessage(
                    Component.literal("Обычный чат отключён. Нажми Y, чтобы открыть чат Maniac."), false);
        }
    }

    private RoundChatEvents() {}
}
