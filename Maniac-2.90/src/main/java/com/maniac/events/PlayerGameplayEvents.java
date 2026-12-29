package com.maniac.events;

import com.maniac.ManiacMod;
import com.maniac.network.ModNetwork;
import com.maniac.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ManiacMod.MODID)
public final class PlayerGameplayEvents {
    private static final String LIVES = "ManiacLives";
    private static final String STAMINA = "ManiacStamina";
    private static final String FLASHLIGHT = ManiacMod.MODID + "FlashlightOn";
    private static final String LIGHT_POS = "ManiacLightPos";

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level().isClientSide) return;
        CompoundTag data = player.getPersistentData();
        if (!data.contains(LIVES)) data.putInt(LIVES, 3);
        if (!data.contains(STAMINA)) data.putInt(STAMINA, 50);

        int stamina = data.getInt(STAMINA);
        if (player.isSprinting()) {
            if (player.tickCount % 3 == 0 && stamina > 0) stamina--;
            if (stamina <= 0) { stamina = 0; player.setSprinting(false); }
        } else if (player.tickCount % 2 == 0 && stamina < 50) stamina++;
        data.putInt(STAMINA, stamina);

        // Persistent player NBT is not automatically mirrored to the client.
        // Send the authoritative role/lives/stamina state at 4 updates per second.
        if (player instanceof ServerPlayer serverPlayer && player.tickCount % 5 == 0) {
            ModNetwork.sendPlayerHudState(serverPlayer, data.getString("ManiacRole"),
                    data.getInt(LIVES), stamina);
        }

        boolean holding = player.getMainHandItem().is(ModItems.FLASHLIGHT.get())
                || player.getOffhandItem().is(ModItems.FLASHLIGHT.get());
        if (data.getBoolean(FLASHLIGHT) && holding && player.tickCount % 4 == 0) {
            updateLight(player, data);
        } else if (!holding || !data.getBoolean(FLASHLIGHT)) {
            removeLight(player, data);
        }
    }

    private static void updateLight(Player player, CompoundTag data) {
        BlockPos next = player.blockPosition().above();
        if (data.contains(LIGHT_POS)) {
            BlockPos old = BlockPos.of(data.getLong(LIGHT_POS));
            if (!old.equals(next) && player.level().getBlockState(old).is(Blocks.LIGHT))
                player.level().removeBlock(old, false);
        }
        if (player.level().isEmptyBlock(next)) {
            player.level().setBlock(next, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 12), 3);
            data.putLong(LIGHT_POS, next.asLong());
        }
    }

    private static void removeLight(Player player, CompoundTag data) {
        if (!data.contains(LIGHT_POS)) return;
        BlockPos old = BlockPos.of(data.getLong(LIGHT_POS));
        if (player.level().getBlockState(old).is(Blocks.LIGHT)) player.level().removeBlock(old, false);
        data.remove(LIGHT_POS);
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide) {
            CompoundTag data = player.getPersistentData();
            int lives = Math.max(0, (data.contains(LIVES) ? data.getInt(LIVES) : 3) - 1);
            data.putInt(LIVES, lives);
            if (lives == 0) data.putString("ManiacRole", "ELIMINATED");
            player.displayClientMessage(Component.literal("Осталось жизней: " + lives), false);
        }
    }

    @SubscribeEvent
    public static void copyPlayerData(PlayerEvent.Clone event) {
        CompoundTag oldData = event.getOriginal().getPersistentData();
        CompoundTag newData = event.getEntity().getPersistentData();
        newData.putInt(LIVES, oldData.contains(LIVES) ? oldData.getInt(LIVES) : 3);
        newData.putInt(STAMINA, 50);
        newData.putBoolean(FLASHLIGHT, false);
        if (oldData.contains("ManiacRole")) newData.putString("ManiacRole", oldData.getString("ManiacRole"));
        if (oldData.contains("ManiacKillerType")) newData.putString("ManiacKillerType", oldData.getString("ManiacKillerType"));
    }

    private PlayerGameplayEvents() {}
}