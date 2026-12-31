package com.eightsidedsquare.angling.core;

import com.eightsidedsquare.angling.common.entity.AnemoneBlockEntity;
import com.eightsidedsquare.angling.common.entity.AnglerfishEntity;
import com.eightsidedsquare.angling.common.entity.AnomalocarisEntity;
import com.eightsidedsquare.angling.common.entity.BubbleEyeEntity;
import com.eightsidedsquare.angling.common.entity.CatfishEntity;
import com.eightsidedsquare.angling.common.entity.CrabEntity;
import com.eightsidedsquare.angling.common.entity.DongfishEntity;
import com.eightsidedsquare.angling.common.entity.FryEntity;
import com.eightsidedsquare.angling.common.entity.MahiMahiEntity;
import com.eightsidedsquare.angling.common.entity.NautilusEntity;
import com.eightsidedsquare.angling.common.entity.PelicanEntity;
import com.eightsidedsquare.angling.common.entity.RoeBlockEntity;
import com.eightsidedsquare.angling.common.entity.SeaSlugEggsBlockEntity;
import com.eightsidedsquare.angling.common.entity.SeaSlugEntity;
import com.eightsidedsquare.angling.common.entity.SeahorseEntity;
import com.eightsidedsquare.angling.common.entity.StarfishBlockEntity;
import com.eightsidedsquare.angling.common.entity.SunfishEntity;
import com.eightsidedsquare.angling.common.entity.UrchinBlockEntity;
import com.eightsidedsquare.angling.core.tags.AnglingBiomeTags;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.Heightmap;

public class AnglingEntities {
    public static final BlockEntityType<RoeBlockEntity> ROE = registerBlockEntity("roe", RoeBlockEntity::new, AnglingBlocks.ROE);
    public static final BlockEntityType<StarfishBlockEntity> STARFISH = registerBlockEntity("starfish", StarfishBlockEntity::new, AnglingBlocks.STARFISH, AnglingBlocks.DEAD_STARFISH);
    public static final BlockEntityType<SeaSlugEggsBlockEntity> SEA_SLUG_EGGS = registerBlockEntity("sea_slug_eggs", SeaSlugEggsBlockEntity::new, AnglingBlocks.SEA_SLUG_EGGS);
    public static final BlockEntityType<AnemoneBlockEntity> ANEMONE = registerBlockEntity("anemone", AnemoneBlockEntity::new, AnglingBlocks.ANEMONE);
    public static final BlockEntityType<UrchinBlockEntity> URCHIN = registerBlockEntity("urchin", UrchinBlockEntity::new, AnglingBlocks.URCHIN);

    public static final EntityType<FryEntity> FRY = register(
        "fry", EntityType.Builder.of(FryEntity::new, MobCategory.WATER_AMBIENT).sized(0.2F, 0.15F)
    );
    public static final EntityType<SunfishEntity> SUNFISH = register(
        "sunfish", EntityType.Builder.of(SunfishEntity::new, MobCategory.WATER_AMBIENT).sized(0.5F, 0.3F)
    );
    public static final EntityType<PelicanEntity> PELICAN = register(
        "pelican", EntityType.Builder.of(PelicanEntity::new, MobCategory.AMBIENT).sized(0.7F, 1.65F)
    );
    public static final EntityType<NautilusEntity> NAUTILUS = register(
        "nautilus", EntityType.Builder.of(NautilusEntity::new, MobCategory.WATER_AMBIENT).sized(0.5F, 0.4F)
    );
    public static final EntityType<SeaSlugEntity> SEA_SLUG = register(
        "sea_slug", EntityType.Builder.of(SeaSlugEntity::new, MobCategory.WATER_AMBIENT).sized(0.5F, 0.3F)
    );
    public static final EntityType<CrabEntity> CRAB = register(
        "crab", EntityType.Builder.of(CrabEntity::new, MobCategory.CREATURE).sized(0.7F, 0.4F)
    );
    public static final EntityType<DongfishEntity> DONGFISH = register(
        "dongfish", EntityType.Builder.of(DongfishEntity::new, MobCategory.WATER_AMBIENT).sized(0.4F, 0.3F)
    );
    public static final EntityType<CatfishEntity> CATFISH = register(
        "catfish", EntityType.Builder.of(CatfishEntity::new, MobCategory.WATER_AMBIENT).sized(0.6F, 0.4F)
    );
    public static final EntityType<SeahorseEntity> SEAHORSE = register(
        "seahorse", EntityType.Builder.of(SeahorseEntity::new, MobCategory.WATER_AMBIENT).sized(0.35F, 0.6F)
    );
    public static final EntityType<BubbleEyeEntity> BUBBLE_EYE = register(
        "bubble_eye", EntityType.Builder.of(BubbleEyeEntity::new, MobCategory.WATER_AMBIENT).sized(0.4F, 0.3F)
    );
    public static final EntityType<AnomalocarisEntity> ANOMALOCARIS = register(
        "anomalocaris", EntityType.Builder.of(AnomalocarisEntity::new, MobCategory.UNDERGROUND_WATER_CREATURE).sized(0.8F, 0.3F)
    );
    public static final EntityType<AnglerfishEntity> ANGLERFISH = register(
        "anglerfish", EntityType.Builder.of(AnglerfishEntity::new, MobCategory.WATER_AMBIENT).sized(0.8F, 0.5F)
    );
    public static final EntityType<MahiMahiEntity> MAHI_MAHI = register(
        "mahi_mahi", EntityType.Builder.of(MahiMahiEntity::new, MobCategory.WATER_AMBIENT).sized(1.0F, 0.8F)
    );

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, AnglingMod.id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    private static <T extends BlockEntity> BlockEntityType<T> registerBlockEntity(
        String name, FabricBlockEntityTypeBuilder.Factory<T> factory, Block... blocks
    ) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, AnglingMod.id(name), FabricBlockEntityTypeBuilder.<T>create(factory, blocks).build());
    }

    public static void init() {
        FabricDefaultAttributeRegistry.register(FRY, FryEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(SUNFISH, AbstractFish.createAttributes());
        FabricDefaultAttributeRegistry.register(PELICAN, PelicanEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(NAUTILUS, AbstractFish.createAttributes());
        FabricDefaultAttributeRegistry.register(SEA_SLUG, SeaSlugEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(CRAB, CrabEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(DONGFISH, AbstractFish.createAttributes());
        FabricDefaultAttributeRegistry.register(CATFISH, AbstractFish.createAttributes());
        FabricDefaultAttributeRegistry.register(SEAHORSE, AbstractFish.createAttributes());
        FabricDefaultAttributeRegistry.register(BUBBLE_EYE, AbstractFish.createAttributes());
        FabricDefaultAttributeRegistry.register(ANOMALOCARIS, AbstractFish.createAttributes());
        FabricDefaultAttributeRegistry.register(ANGLERFISH, AbstractFish.createAttributes());
        FabricDefaultAttributeRegistry.register(MAHI_MAHI, MahiMahiEntity.createAttributes());

        SpawnPlacements.register(FRY, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
        SpawnPlacements.register(SUNFISH, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
        SpawnPlacements.register(PELICAN, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
        SpawnPlacements.register(NAUTILUS, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, NautilusEntity::canSpawn);
        SpawnPlacements.register(SEA_SLUG, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
        SpawnPlacements.register(CRAB, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CrabEntity::canSpawn);
        SpawnPlacements.register(DONGFISH, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
        SpawnPlacements.register(CATFISH, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
        SpawnPlacements.register(SEAHORSE, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
        SpawnPlacements.register(BUBBLE_EYE, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
        SpawnPlacements.register(ANOMALOCARIS, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AnomalocarisEntity::canSpawn);
        SpawnPlacements.register(ANGLERFISH, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, NautilusEntity::canSpawn);
        SpawnPlacements.register(MAHI_MAHI, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);

        BiomeModifications.addSpawn(BiomeSelectors.tag(AnglingBiomeTags.SUNFISH_SPAWN_IN), MobCategory.WATER_AMBIENT, SUNFISH, 5, 2, 5);
        BiomeModifications.addSpawn(BiomeSelectors.tag(AnglingBiomeTags.SEA_SLUG_SPAWN_IN), MobCategory.WATER_AMBIENT, SEA_SLUG, 4, 1, 3);
        BiomeModifications.addSpawn(BiomeSelectors.tag(AnglingBiomeTags.NAUTILUS_SPAWN_IN), MobCategory.WATER_AMBIENT, NAUTILUS, 4, 1, 3);
        BiomeModifications.addSpawn(BiomeSelectors.tag(AnglingBiomeTags.CATFISH_SPAWN_IN), MobCategory.WATER_AMBIENT, CATFISH, 1, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.tag(AnglingBiomeTags.CRAB_SPAWN_IN), MobCategory.CREATURE, CRAB, 8, 3, 5);
        BiomeModifications.addSpawn(BiomeSelectors.tag(AnglingBiomeTags.SEAHORSE_SPAWN_IN), MobCategory.WATER_AMBIENT, SEAHORSE, 4, 3, 8);
        BiomeModifications.addSpawn(BiomeSelectors.tag(AnglingBiomeTags.BUBBLE_EYE_SPAWN_IN), MobCategory.WATER_AMBIENT, BUBBLE_EYE, 4, 2, 3);
        BiomeModifications.addSpawn(BiomeSelectors.tag(AnglingBiomeTags.ANOMALOCARIS_SPAWN_IN), MobCategory.UNDERGROUND_WATER_CREATURE, ANOMALOCARIS, 20, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.tag(AnglingBiomeTags.ANGLERFISH_SPAWN_IN), MobCategory.WATER_AMBIENT, ANGLERFISH, 6, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.tag(AnglingBiomeTags.MAHI_MAHI_SPAWN_IN), MobCategory.WATER_AMBIENT, MAHI_MAHI, 4, 1, 2);
    }
}
