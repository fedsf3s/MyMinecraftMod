package com.maniac.network;

import com.maniac.ManiacMod;
import com.maniac.client.LobbyScreen;
import com.maniac.events.KillerAbilityManager;
import com.maniac.room.RoomManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class ModNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ManiacMod.MODID, "main"),
            () -> VERSION, VERSION::equals, VERSION::equals);
    private static int packetId = 0;

    public static void register() {
        CHANNEL.messageBuilder(LobbyActionPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(LobbyActionPacket::encode).decoder(LobbyActionPacket::new)
                .consumerMainThread(LobbyActionPacket::handle).add();
        CHANNEL.messageBuilder(LobbyStatePacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(LobbyStatePacket::encode).decoder(LobbyStatePacket::new)
                .consumerMainThread(LobbyStatePacket::handle).add();
        CHANNEL.messageBuilder(AbilityPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(AbilityPacket::encode).decoder(AbilityPacket::new)
                .consumerMainThread(AbilityPacket::handle).add();
        CHANNEL.messageBuilder(RoundChatPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(RoundChatPacket::encode).decoder(RoundChatPacket::new)
                .consumerMainThread(RoundChatPacket::handle).add();
    }

    public static void sendState(ServerPlayer player, String message, String roomCode,
                                 String choice, boolean host, String roomList, String members) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new LobbyStatePacket(message, roomCode, choice, host, roomList, members));
    }

    public static class LobbyActionPacket {
        private final String action;
        private final String value;
        public LobbyActionPacket(String action, String value) { this.action = action; this.value = value; }
        public LobbyActionPacket(FriendlyByteBuf buffer) {
            action = buffer.readUtf(32);
            value = buffer.readUtf(64);
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeUtf(action, 32);
            buffer.writeUtf(value, 64);
        }
        public void handle(Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) RoomManager.handle(player, action, value);
            });
            context.setPacketHandled(true);
        }
    }

    public static class LobbyStatePacket {
        private final String message, roomCode, choice, roomList, members;
        private final boolean host;
        public LobbyStatePacket(String message, String roomCode, String choice, boolean host,
                                String roomList, String members) {
            this.message = message; this.roomCode = roomCode; this.choice = choice;
            this.host = host; this.roomList = roomList; this.members = members;
        }
        public LobbyStatePacket(FriendlyByteBuf buffer) {
            message = buffer.readUtf(256); roomCode = buffer.readUtf(16); choice = buffer.readUtf(16);
            host = buffer.readBoolean(); roomList = buffer.readUtf(2048); members = buffer.readUtf(512);
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeUtf(message, 256); buffer.writeUtf(roomCode, 16); buffer.writeUtf(choice, 16);
            buffer.writeBoolean(host); buffer.writeUtf(roomList, 2048); buffer.writeUtf(members, 512);
        }
        public void handle(Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> LobbyScreen.updateState(message, roomCode, choice, host, roomList, members));
            context.setPacketHandled(true);
        }
    }

    public static class AbilityPacket {
        private final int ability;
        public AbilityPacket(int ability) { this.ability = ability; }
        public AbilityPacket(FriendlyByteBuf buffer) { ability = buffer.readInt(); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeInt(ability); }
        public void handle(Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) KillerAbilityManager.use(player, ability);
            });
            context.setPacketHandled(true);
        }
    }

    public static class RoundChatPacket {
        private final String message;
        public RoundChatPacket(String message) { this.message = message; }
        public RoundChatPacket(FriendlyByteBuf buffer) { message = buffer.readUtf(160); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeUtf(message, 160); }
        public void handle(Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) RoomManager.sendRoundChat(player, message);
            });
            context.setPacketHandled(true);
        }
    }

    private ModNetwork() {}
}
