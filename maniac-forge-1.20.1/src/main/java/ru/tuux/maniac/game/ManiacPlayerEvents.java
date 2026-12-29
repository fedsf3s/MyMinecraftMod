package ru.tuux.maniac.game;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.tuux.maniac.ManiacMod;

@Mod.EventBusSubscriber(modid = ManiacMod.MOD_ID)
public final class ManiacPlayerEvents {
    private ManiacPlayerEvents() {}

    @SubscribeEvent
    public static void clonePlayer(PlayerEvent.Clone event) {
        event.getEntity().getPersistentData().putAll(event.getOriginal().getPersistentData());
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !ManiacRound.role(player).isEmpty()) {
            player.sendSystemMessage(Component.literal("§eТвоя роль в MANIAC: " + ManiacRound.role(player)));
        }
    }
}
