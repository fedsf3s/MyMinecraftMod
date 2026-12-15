package com.maniac.registry;

import com.maniac.ManiacMod;
import com.maniac.entity.NunEntity;
import com.maniac.entity.PennywiseEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ManiacMod.MODID);

    public static final RegistryObject<EntityType<NunEntity>> NUN = ENTITY_TYPES.register(
            "nun", () -> EntityType.Builder.of(NunEntity::new, MobCategory.MONSTER)
                    .sized(0.7F, 2.15F).clientTrackingRange(8).build("maniac:nun"));

    public static final RegistryObject<EntityType<PennywiseEntity>> PENNYWISE = ENTITY_TYPES.register(
            "pennywise", () -> EntityType.Builder.of(PennywiseEntity::new, MobCategory.MONSTER)
                    .sized(0.7F, 2.15F).clientTrackingRange(8).build("maniac:pennywise"));

    private ModEntities() {}
}
