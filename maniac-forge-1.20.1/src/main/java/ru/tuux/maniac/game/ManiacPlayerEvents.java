package ru.tuux.maniac.game;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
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

    @SubscribeEvent
    public static void playerDied(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer dead) || !ManiacRound.isActive()) return;
        MinecraftServer server = dead.getServer();
        if (server == null) return;
        server.execute(() -> {
            if (!ManiacRound.isActive()) return;
            List<ServerPlayer> players = server.getPlayerList().getPlayers();
            if (dead.getUUID().equals(ManiacRound.getKiller())) {
                players.forEach(p -> p.sendSystemMessage(Component.literal("§aВыжившие победили! Маньяк устранён.")));
                ManiacRound.stop(players);
                return;
            }
            boolean anySurvivorAlive = players.stream()
                    .anyMatch(p -> "survivor".equals(ManiacRound.role(p)) && p.isAlive());
            if (!anySurvivorAlive) {
                players.forEach(p -> p.sendSystemMessage(Component.literal("§cМаньяк победил! Все выжившие устранены.")));
                ManiacRound.stop(players);
            }
        });
    }
}
