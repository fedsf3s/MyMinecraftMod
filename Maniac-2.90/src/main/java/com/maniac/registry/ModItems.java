package com.maniac.registry;

import com.maniac.ManiacMod;
import com.maniac.item.BandageItem;
import com.maniac.item.MedkitItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ManiacMod.MODID);

    public static final RegistryObject<Item> FLASHLIGHT = ITEMS.register(
            "flashlight", () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> MEDKIT = ITEMS.register(
            "medkit", () -> new MedkitItem(new Item.Properties().stacksTo(4)));

    public static final RegistryObject<Item> BANDAGE = ITEMS.register(
            "bandage", () -> new BandageItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> NUN_SPAWN_EGG = ITEMS.register(
            "nun_spawn_egg", () -> new ForgeSpawnEggItem(
                    ModEntities.NUN, 0x17131A, 0xD6D0C8, new Item.Properties()));

    public static final RegistryObject<Item> GENERATOR_ITEM = ITEMS.register(
            "generator", () -> new BlockItem(ModBlocks.GENERATOR.get(), new Item.Properties()));

    private ModItems() {}
}
