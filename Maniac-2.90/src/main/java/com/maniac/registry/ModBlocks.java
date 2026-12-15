package com.maniac.registry;

import com.maniac.ManiacMod;
import com.maniac.block.BearTrapBlock;
import com.maniac.block.FakeGeneratorBlock;
import com.maniac.block.GeneratorBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ManiacMod.MODID);

    public static final RegistryObject<Block> GENERATOR = BLOCKS.register(
            "generator",
            () -> new GeneratorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .sound(SoundType.METAL).requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> BEAR_TRAP = BLOCKS.register(
            "bear_trap",
            () -> new BearTrapBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(2.0F, 4.0F)
                    .sound(SoundType.METAL).noOcclusion()));

    public static final RegistryObject<Block> FAKE_GENERATOR = BLOCKS.register(
            "fake_generator",
            () -> new FakeGeneratorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .sound(SoundType.METAL).requiresCorrectToolForDrops()));

    private ModBlocks() {}
}
