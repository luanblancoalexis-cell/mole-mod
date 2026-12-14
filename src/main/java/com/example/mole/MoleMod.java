package com.example.mole;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;

public class MoleMod implements ModInitializer {
    public static final String MOD_ID = "mole";

    public static Item MOLE_SPAWN_EGG;

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(ModEntities.MOLE, MoleEntity.createMoleAttributes());

        SpawnRestriction.register(ModEntities.MOLE, SpawnLocationTypes.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDark);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), SpawnGroup.MONSTER,
                ModEntities.MOLE, 40, 1, 2);

        MOLE_SPAWN_EGG = Registry.register(Registries.ITEM,
                Identifier.of(MOD_ID, "mole_spawn_egg"),
                new SpawnEggItem(ModEntities.MOLE, 0x5B4636, 0xD9A79A, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS)
                .register(entries -> entries.add(MOLE_SPAWN_EGG));
    }
}
