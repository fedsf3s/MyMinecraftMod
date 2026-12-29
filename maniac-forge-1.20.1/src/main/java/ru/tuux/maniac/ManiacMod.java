package ru.tuux.maniac;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import ru.tuux.maniac.registry.ManiacItems;
import ru.tuux.maniac.registry.ManiacBlocks;
import ru.tuux.maniac.network.ManiacNetwork;

@Mod(ManiacMod.MOD_ID)
public final class ManiacMod {
    public static final String MOD_ID = "maniac";
    public ManiacMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ManiacBlocks.BLOCKS.register(bus);
        ManiacItems.ITEMS.register(bus);
        ManiacNetwork.register();
    }
}
