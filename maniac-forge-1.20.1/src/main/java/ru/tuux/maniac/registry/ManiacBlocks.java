package ru.tuux.maniac.registry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.tuux.maniac.ManiacMod;
import ru.tuux.maniac.block.GeneratorBlock;

public final class ManiacBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ManiacMod.MOD_ID);
    public static final RegistryObject<Block> GENERATOR = BLOCKS.register("generator",
        () -> new GeneratorBlock(BlockBehaviour.Properties.of().strength(3.0F).noOcclusion()));
    private ManiacBlocks() {}
}
