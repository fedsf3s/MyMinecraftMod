package ru.tuux.maniac.registry;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import ru.tuux.maniac.registry.ManiacBlocks;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.tuux.maniac.ManiacMod;
import ru.tuux.maniac.item.CrowbarItem;
import ru.tuux.maniac.item.MedkitItem;
import ru.tuux.maniac.item.FuelCanisterItem;

public final class ManiacItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ManiacMod.MOD_ID);
    public static final RegistryObject<Item> GENERATOR = ITEMS.register("generator", () -> new BlockItem(ManiacBlocks.GENERATOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> CROWBAR = ITEMS.register("crowbar", () -> new CrowbarItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> MEDKIT = ITEMS.register("medkit", () -> new MedkitItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> FUEL_CANISTER = ITEMS.register("fuel_canister", () -> new FuelCanisterItem(new Item.Properties().stacksTo(1)));
    private ManiacItems() {}
}
