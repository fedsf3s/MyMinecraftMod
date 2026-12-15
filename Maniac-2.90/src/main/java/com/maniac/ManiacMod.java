package com.maniac;

import com.maniac.network.ModNetwork;
import com.maniac.registry.ModBlocks;
import com.maniac.registry.ModEntities;
import com.maniac.registry.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ManiacMod.MODID)
public class ManiacMod {
    public static final String MODID = "maniac";

    public ManiacMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModEntities.ENTITY_TYPES.register(modBus);
        ModNetwork.register();
        modBus.addListener(this::addCreativeTabContent);
    }

    private void addCreativeTabContent(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.FLASHLIGHT);
            event.accept(ModItems.CROWBAR);
            event.accept(ModItems.MEDKIT);
            event.accept(ModItems.BANDAGE);
            event.accept(ModItems.FUEL_CAN);
            event.accept(ModItems.GENERATOR_PART);
            event.accept(ModItems.NUN_SPAWN_EGG);
            event.accept(ModItems.PENNYWISE_SPAWN_EGG);
            event.accept(ModItems.GENERATOR_ITEM);
        }
    }
}
