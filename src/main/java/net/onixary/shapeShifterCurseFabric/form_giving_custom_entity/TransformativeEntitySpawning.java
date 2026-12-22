package net.onixary.shapeShifterCurseFabric.form_giving_custom_entity;

import net.minecraft.entity.passive.AnimalEntity;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.Pool;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureSpawns;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.biome.SpawnSettings;
import net.minecraft.world.gen.structure.Structure;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.axolotl.TransformativeAxolotlEntity;
import net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.bat.TransformativeBatEntity;
import net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.ocelot.TransformativeOcelotEntity;
import net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.spider.TransformativeSpiderEntity;
import net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.wolf.TransformativeWolfEntity;

import java.util.Map;
import java.util.stream.Collectors;

public class TransformativeEntitySpawning {
    public static void addEntitySpawns() {
        SpawnRestriction.register(ShapeShifterCurseFabric.T_DEER, SpawnRestriction.Location.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::isValidNaturalSpawn);
        // 普通森林每 12×12 个新区块约抽中 1.9 次鹿灵（144 × 1/9 × 6/51），落点仍须满足动物生成条件。
        BiomeModifications.addSpawn(BiomeSelectors.tag(BiomeTags.IS_FOREST).and(BiomeSelectors.tag(BiomeTags.IS_JUNGLE).negate()),
                SpawnGroup.CREATURE, ShapeShifterCurseFabric.T_DEER, 6, 1, 1);
        // T_OCELOT
        SpawnRestriction.register(
                ShapeShifterCurseFabric.T_OCELOT,
                SpawnRestriction.Location.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING,
                TransformativeOcelotEntity::canCustomSpawn
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(BiomeKeys.JUNGLE)
                        .or(BiomeSelectors.includeByKey(BiomeKeys.BAMBOO_JUNGLE)),
                SpawnGroup.MONSTER,
                ShapeShifterCurseFabric.T_OCELOT,
                10,
                2,
                4
        );
        // T_AXOLOTL
        SpawnRestriction.register(
                ShapeShifterCurseFabric.T_AXOLOTL,
                SpawnRestriction.Location.IN_WATER,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                TransformativeAxolotlEntity::canCustomSpawn
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(BiomeKeys.LUSH_CAVES),
                SpawnGroup.AXOLOTLS,
                ShapeShifterCurseFabric.T_AXOLOTL,
                8,
                2,
                3
        );
        // T_BAT
        SpawnRestriction.register(
                ShapeShifterCurseFabric.T_BAT,
                SpawnRestriction.Location.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                TransformativeBatEntity::canCustomSpawn
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
                SpawnGroup.AMBIENT,
                ShapeShifterCurseFabric.T_BAT,
                8,
                1,
                3
        );
        // T_WOLF
        SpawnRestriction.register(
                ShapeShifterCurseFabric.T_WOLF,
                SpawnRestriction.Location.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                TransformativeWolfEntity::canCustomSpawn
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(BiomeKeys.DESERT),
                SpawnGroup.CREATURE,
                ShapeShifterCurseFabric.T_WOLF,
                2,  // 1/2 兔子的权重
                1,
                2
        );
        // T_SPIDER
        SpawnRestriction.register(
                ShapeShifterCurseFabric.T_SPIDER,
                SpawnRestriction.Location.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                TransformativeSpiderEntity::canCustomSpawn
        );

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            Structure structure = server.getOverworld().getRegistryManager().get(RegistryKeys.STRUCTURE).get(new Identifier("minecraft", "desert_pyramid"));
            if (structure != null) {
                Map<SpawnGroup, StructureSpawns> oldSpawns = structure.getStructureSpawns();
                Map<SpawnGroup, StructureSpawns> spawns = oldSpawns.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
                spawns.put(SpawnGroup.CREATURE, new StructureSpawns(StructureSpawns.BoundingBox.PIECE, Pool.of(new SpawnSettings.SpawnEntry(ShapeShifterCurseFabric.T_WOLF, 20, 3, 5))));
                structure.config.spawnOverrides = spawns;
            }
            for (RegistryEntry<Structure> structureEntry : server.getOverworld().getRegistryManager().get(RegistryKeys.STRUCTURE).iterateEntries(TagKey.of(RegistryKeys.STRUCTURE, new Identifier("minecraft", "mineshaft")))) {
                structure = structureEntry.value();
                if (structure != null) {
                    Map<SpawnGroup, StructureSpawns> oldSpawns = structure.getStructureSpawns();
                    Map<SpawnGroup, StructureSpawns> spawns = oldSpawns.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
                    spawns.put(SpawnGroup.MONSTER, new StructureSpawns(StructureSpawns.BoundingBox.PIECE, Pool.of(new SpawnSettings.SpawnEntry(ShapeShifterCurseFabric.T_SPIDER, 5, 1, 2))));
                    structure.config.spawnOverrides = spawns;
                }
            }
        });
    }
}
