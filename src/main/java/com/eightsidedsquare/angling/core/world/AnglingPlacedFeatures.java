package com.eightsidedsquare.angling.core.world;

import com.eightsidedsquare.angling.core.AnglingMod;
import com.eightsidedsquare.angling.core.tags.AnglingBiomeTags;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;

/** The features themselves live in {@code data/angling/worldgen}; this only hooks them up to biomes. */
public class AnglingPlacedFeatures {
    private static void addFeature(String name, GenerationStep.Decoration step, TagKey<Biome> tag) {
        BiomeModifications.addFeature(BiomeSelectors.tag(tag), step, ResourceKey.create(Registries.PLACED_FEATURE, AnglingMod.id(name)));
    }

    public static void init() {
        addFeature("oyster_reef", GenerationStep.Decoration.VEGETAL_DECORATION, AnglingBiomeTags.OYSTER_REEF_BIOMES);
        addFeature("clams", GenerationStep.Decoration.VEGETAL_DECORATION, AnglingBiomeTags.CLAMS_BIOMES);
        addFeature("patch_duckweed", GenerationStep.Decoration.VEGETAL_DECORATION, AnglingBiomeTags.DUCKWEED_BIOMES);
        addFeature("patch_sargassum", GenerationStep.Decoration.VEGETAL_DECORATION, AnglingBiomeTags.SARGASSUM_BIOMES);
        addFeature("patch_papyrus", GenerationStep.Decoration.VEGETAL_DECORATION, AnglingBiomeTags.PAPYRUS_BIOMES);
        addFeature("wormy_block", GenerationStep.Decoration.UNDERGROUND_ORES, BiomeTags.IS_OVERWORLD);
    }
}
