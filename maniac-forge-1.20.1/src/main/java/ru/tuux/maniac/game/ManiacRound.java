package ru.tuux.maniac.game;

import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.DimensionDataStorage;

/** Server-authoritative round state. Roles are stored on player persistent data. */
public final class ManiacRound {
    private static final String ROLE_KEY = "ManiacRole";
    private static final String ROUND_KEY = "ManiacRoundActive";
    private static boolean active;
    private static UUID killer;

    private ManiacRound() {}

    public static boolean isActive() { return active; }
    public static UUID getKiller() { return killer; }

    public static boolean start(Collection<ServerPlayer> players) {
        if (players.size() < 2) return false;
        ServerPlayer[] list = players.toArray(ServerPlayer[]::new);
        return start(players, list[ThreadLocalRandom.current().nextInt(list.length)]);
    }

    public static boolean start(Collection<ServerPlayer> players, ServerPlayer selectedKiller) {
        if (active || players.size() < 2 || !players.contains(selectedKiller)) return false;
        killer = selectedKiller.getUUID();
        active = true;
        for (ServerPlayer player : players) {
            boolean isKiller = player.getUUID().equals(killer);
            player.getPersistentData().putString(ROLE_KEY, isKiller ? "killer" : "survivor");
            player.getPersistentData().putBoolean(ROUND_KEY, true);
            player.sendSystemMessage(Component.literal(isKiller ? "§cТы — МАНЬЯК! Найди всех выживших." : "§aТы — ВЫЖИВШИЙ! Выполняй задания и спасайся."));
        }
        return true;
    }

    public static void stop(Collection<ServerPlayer> players) {
        active = false;
        killer = null;
        for (ServerPlayer player : players) {
            player.getPersistentData().remove(ROLE_KEY);
            player.getPersistentData().remove(ROUND_KEY);
            player.sendSystemMessage(Component.literal("§eРаунд завершён."));
        }
    }

    public static String role(ServerPlayer player) {
        return player.getPersistentData().getString(ROLE_KEY);
    }
}
