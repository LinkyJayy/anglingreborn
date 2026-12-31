package com.eightsidedsquare.angling.core.world;

import com.eightsidedsquare.angling.common.feature.NoisePatchFeature;
import com.eightsidedsquare.angling.common.feature.WaterloggablePatchFeature;
import com.eightsidedsquare.angling.common.feature.WormyBlockFeature;
import com.eightsidedsquare.angling.core.AnglingMod;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.Feature;

public class AnglingFeatures {
    private static void register(String name, MapCodec<? extends Feature> codec) {
        Registry.register(BuiltInRegistries.FEATURE_TYPE, AnglingMod.id(name), codec);
    }

    public static void init() {
        register("waterloggable_patch", WaterloggablePatchFeature.CODEC);
        register("wormy_block", WormyBlockFeature.CODEC);
        register("noise_patch", NoisePatchFeature.CODEC);
    }
}
