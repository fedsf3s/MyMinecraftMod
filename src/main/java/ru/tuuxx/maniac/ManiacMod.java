package ru.tuuxx.maniac;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ManiacMod implements ModInitializer {
    public static final String MOD_ID = "maniac";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static Item registerItem(String name) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, key, new Item(new Item.Settings().maxCount(1)));
    }

    public static final Item FLASHLIGHT = registerItem("flashlight");
    public static final Item CROWBAR = registerItem("crowbar");
    public static final Item MEDKIT = registerItem("medkit");
    public static final Item BANDAGE = registerItem("bandage");
    public static final Item FUEL_CAN = registerItem("fuel_can");
    public static final Item GENERATOR_PART = registerItem("generator_part");

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(FLASHLIGHT);
            entries.add(CROWBAR);
            entries.add(MEDKIT);
            entries.add(BANDAGE);
            entries.add(FUEL_CAN);
            entries.add(GENERATOR_PART);
        });
        LOGGER.info("Maniac items and resource assets initialized");
    }
}
