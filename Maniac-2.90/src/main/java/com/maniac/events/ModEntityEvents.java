package com.maniac.events;

import com.maniac.ManiacMod;
import com.maniac.entity.NunEntity;
import com.maniac.registry.ModEntities;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ManiacMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntityEvents {
    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.NUN.get(), NunEntity.createAttributes().build());
        event.put(ModEntities.PENNYWISE.get(), NunEntity.createAttributes().build());
    }

    private ModEntityEvents() {}
}
