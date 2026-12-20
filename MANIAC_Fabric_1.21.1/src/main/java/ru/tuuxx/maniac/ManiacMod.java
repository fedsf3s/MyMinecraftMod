package ru.tuuxx.maniac;

import net.fabricmc.api.ModInitializer;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ManiacMod implements ModInitializer {
    public static final String MOD_ID = "maniac";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final Item FLASHLIGHT = register("flashlight", new Item(new Item.Settings().maxCount(1)));
    public static final Item CROWBAR = register("crowbar", new Item(new Item.Settings().maxCount(1)));
    public static final Item MEDKIT = register("medkit", new Item(new Item.Settings().maxCount(1)));
    public static final Item BANDAGE = register("bandage", new Item(new Item.Settings().maxCount(8)));
    public static final Item CANISTER = register("canister", new Item(new Item.Settings().maxCount(1)));
    public static final Item GENERATOR_PART = register("generator_part", new Item(new Item.Settings().maxCount(16)));

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(MOD_ID, name), item);
    }

    @Override public void onInitialize() {
        LOGGER.info("MANIAC loaded: survivor equipment registered. Gameplay systems are being added in stages.");
    }
}