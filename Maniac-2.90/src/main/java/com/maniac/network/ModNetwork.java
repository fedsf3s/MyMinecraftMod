package com.maniac.network;

import com.maniac.ManiacMod;
import com.maniac.client.GeneratorRepairScreen;
import com.maniac.client.LobbyScreen;
import com.maniac.events.GeneratorRepairHandler;
import com.maniac.events.KillerAbilityManager;
import com.maniac.room.RoomManager;
import net.minecraft.core.BlockPos;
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
                .encoder(LobbyActionPacket::encode).decoder(LobbyActionPacket::new).consumerMainThread(LobbyActionPacket::handle).add();
        CHANNEL.messageBuilder(LobbyStatePacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(LobbyStatePacket::encode).decoder(LobbyStatePacket::new).consumerMainThread(LobbyStatePacket::handle).add();
        CHANNEL.messageBuilder(AbilityPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(AbilityPacket::encode).decoder(AbilityPacket::new).consumerMainThread(AbilityPacket::handle).add();
        CHANNEL.messageBuilder(ScarePacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ScarePacket::encode).decoder(ScarePacket::new).consumerMainThread(ScarePacket::handle).add();
        CHANNEL.messageBuilder(RoundChatPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(RoundChatPacket::encode).decoder(RoundChatPacket::new).consumerMainThread(RoundChatPacket::handle).add();
        CHANNEL.messageBuilder(RequestRepairPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(RequestRepairPacket::encode).decoder(RequestRepairPacket::new).consumerMainThread(RequestRepairPacket::handle).add();
        CHANNEL.messageBuilder(RepairGameStartPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(RepairGameStartPacket::encode).decoder(RepairGameStartPacket::new).consumerMainThread(RepairGameStartPacket::handle).add();
        CHANNEL.messageBuilder(CompleteRepairPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(CompleteRepairPacket::encode).decoder(CompleteRepairPacket::new).consumerMainThread(CompleteRepairPacket::handle).add();
        CHANNEL.messageBuilder(GeneratorCountPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(GeneratorCountPacket::encode).decoder(GeneratorCountPacket::new).consumerMainThread(GeneratorCountPacket::handle).add();
        CHANNEL.messageBuilder(PlayerHudStatePacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PlayerHudStatePacket::encode).decoder(PlayerHudStatePacket::new).consumerMainThread(PlayerHudStatePacket::handle).add();
    }

    public static void sendGeneratorCount(ServerPlayer player, int completed) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new GeneratorCountPacket(completed));
    }

    public static void sendPlayerHudState(ServerPlayer player, String role, int lives, int stamina) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new PlayerHudStatePacket(role, lives, stamina));
    }

    public static void sendScare(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ScarePacket());
    }

    public static void sendState(ServerPlayer player, String message, String roomCode,
                                 String choice, boolean host, String roomList, String members) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new LobbyStatePacket(message, roomCode, choice, host, roomList, members));
    }

    public static void sendRepairStart(ServerPlayer player, BlockPos pos, int type,
                                       int a, int b, int c, int token) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new RepairGameStartPacket(pos, type, a, b, c, token));
    }

    public static class LobbyActionPacket {
        private final String action, value;
        public LobbyActionPacket(String action, String value) { this.action = action; this.value = value; }
        public LobbyActionPacket(FriendlyByteBuf buffer) { action = buffer.readUtf(32); value = buffer.readUtf(64); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeUtf(action, 32); buffer.writeUtf(value, 64); }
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
        public LobbyStatePacket(String message, String roomCode, String choice, boolean host, String roomList, String members) {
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

    public static class GeneratorCountPacket {
        private final int completed;
        public GeneratorCountPacket(int completed) { this.completed = Math.max(0, Math.min(6, completed)); }
        public GeneratorCountPacket(FriendlyByteBuf buffer) { completed = Math.max(0, Math.min(6, buffer.readInt())); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeInt(completed); }
        public void handle(Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> com.maniac.client.SurvivorHud.setGeneratorCount(completed));
            context.setPacketHandled(true);
        }
    }

    public static class PlayerHudStatePacket {
        private final String role;
        private final int lives;
        private final int stamina;
        public PlayerHudStatePacket(String role, int lives, int stamina) {
            this.role = role == null ? "" : role;
            this.lives = Math.max(0, Math.min(3, lives));
            this.stamina = Math.max(0, Math.min(50, stamina));
        }
        public PlayerHudStatePacket(FriendlyByteBuf buffer) {
            role = buffer.readUtf(16);
            lives = Math.max(0, Math.min(3, buffer.readInt()));
            stamina = Math.max(0, Math.min(50, buffer.readInt()));
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeUtf(role, 16);
            buffer.writeInt(lives);
            buffer.writeInt(stamina);
        }
        public void handle(Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> com.maniac.client.SurvivorHud.updatePlayerState(role, lives, stamina));
            context.setPacketHandled(true);
        }
    }

    public static class ScarePacket {
        public ScarePacket() {}
        public ScarePacket(FriendlyByteBuf buffer) {}
        public void encode(FriendlyByteBuf buffer) {}
        public void handle(Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> com.maniac.client.SurvivorHud.triggerScare());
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

    public static class RequestRepairPacket {
        private final BlockPos pos;
        public RequestRepairPacket(BlockPos pos) { this.pos = pos; }
        public RequestRepairPacket(FriendlyByteBuf buffer) { pos = buffer.readBlockPos(); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeBlockPos(pos); }
        public void handle(Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) GeneratorRepairHandler.request(player, pos);
            });
            context.setPacketHandled(true);
        }
    }

    public static class RepairGameStartPacket {
        private final BlockPos pos;
        private final int type, a, b, c, token;
        public RepairGameStartPacket(BlockPos pos, int type, int a, int b, int c, int token) {
            this.pos = pos; this.type = type; this.a = a; this.b = b; this.c = c; this.token = token;
        }
        public RepairGameStartPacket(FriendlyByteBuf buffer) {
            pos = buffer.readBlockPos(); type = buffer.readInt();
            a = buffer.readInt(); b = buffer.readInt(); c = buffer.readInt(); token = buffer.readInt();
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(pos); buffer.writeInt(type); buffer.writeInt(a); buffer.writeInt(b); buffer.writeInt(c); buffer.writeInt(token);
        }
        public void handle(Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> net.minecraft.client.Minecraft.getInstance().setScreen(
                    new GeneratorRepairScreen(pos, type, a, b, c, token)));
            context.setPacketHandled(true);
        }
    }

    public static class CompleteRepairPacket {
        private final BlockPos pos;
        private final int type, a, b, c, token;
        public CompleteRepairPacket(BlockPos pos, int type, int a, int b, int c, int token) {
            this.pos = pos; this.type = type; this.a = a; this.b = b; this.c = c; this.token = token;
        }
        public CompleteRepairPacket(FriendlyByteBuf buffer) {
            pos = buffer.readBlockPos(); type = buffer.readInt();
            a = buffer.readInt(); b = buffer.readInt(); c = buffer.readInt(); token = buffer.readInt();
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(pos); buffer.writeInt(type); buffer.writeInt(a); buffer.writeInt(b); buffer.writeInt(c); buffer.writeInt(token);
        }
        public void handle(Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) GeneratorRepairHandler.complete(player, pos, type, a, b, c, token);
            });
            context.setPacketHandled(true);
        }
    }
    private ModNetwork() {}
}