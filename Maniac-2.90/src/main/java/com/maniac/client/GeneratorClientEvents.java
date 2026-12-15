package com.maniac.client;

import com.maniac.ManiacMod;
import com.maniac.block.GeneratorBlock;
import com.maniac.network.ModNetwork;
import com.maniac.registry.ModBlocks;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ManiacMod.MODID, value = Dist.CLIENT)
public final class GeneratorClientEvents {
    @SubscribeEvent
    public static void onRightClickGenerator(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getLevel().isClientSide || !event.getEntity().isShiftKeyDown()) return;
        var state = event.getLevel().getBlockState(event.getPos());
        if (!state.is(ModBlocks.GENERATOR.get())
                || !state.getValue(GeneratorBlock.FUELED)
                || state.getValue(GeneratorBlock.REPAIRED)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.RequestRepairPacket(event.getPos()));
    }
    private GeneratorClientEvents() {}
}