package com.fedsf3s.brokengenerator.registry;

import com.fedsf3s.brokengenerator.BrokenGeneratorMod;
import com.fedsf3s.brokengenerator.block.BrokenGeneratorBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BrokenGeneratorMod.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BrokenGeneratorMod.MOD_ID);

    public static final RegistryObject<Block> BROKEN_GENERATOR = BLOCKS.register(
            "broken_generator",
            () -> new BrokenGeneratorBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(3.5F, 6.0F)
                            .sound(SoundType.METAL)
                            .lightLevel(state -> state.getValue(BrokenGeneratorBlock.REPAIRED) ? 12 : 0)
                            .noOcclusion()
            )
    );

    public static final RegistryObject<Item> BROKEN_GENERATOR_ITEM = ITEMS.register(
            "broken_generator",
            () -> new BlockItem(BROKEN_GENERATOR.get(), new Item.Properties())
    );

    private ModBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }
}
