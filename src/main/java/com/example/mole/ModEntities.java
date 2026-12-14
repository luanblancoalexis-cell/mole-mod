package com.example.mole;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final EntityType<MoleEntity> MOLE = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MoleMod.MOD_ID, "mole"),
            EntityType.Builder.create(MoleEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.8f, 0.6f)
                    .maxTrackingRange(8)
                    .build("mole"));
}
