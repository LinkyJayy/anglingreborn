package com.eightsidedsquare.angling.common.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/** Places blocks in a circle wherever a randomly seeded noise is above a threshold. */
public record NoisePatchFeature(Holder<BlockStateProvider> toPlace, int offset, double octave, double threshold, IntProvider radius) implements Feature {
    public static final MapCodec<NoisePatchFeature> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                BlockStateProvider.CODEC.fieldOf("to_place").forGetter(NoisePatchFeature::toPlace),
                Codec.INT.optionalFieldOf("offset", -4).forGetter(NoisePatchFeature::offset),
                Codec.DOUBLE.optionalFieldOf("octave", 1.1).forGetter(NoisePatchFeature::octave),
                Codec.DOUBLE.optionalFieldOf("threshold", 0.5).forGetter(NoisePatchFeature::threshold),
                IntProviders.CODEC.optionalFieldOf("radius", UniformInt.of(10, 20)).forGetter(NoisePatchFeature::radius)
            )
            .apply(instance, NoisePatchFeature::new)
    );

    @Override
    public MapCodec<NoisePatchFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        Noise noise = NormalNoise.createParity(this.offset, this.octave).create(random);
        int radius = this.radius.sample(random);

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z < radius * radius && noise.get(origin.getX() + x, origin.getY(), origin.getZ() + z) > this.threshold) {
                    BlockPos pos = origin.offset(x, 0, z);
                    BlockState state = this.toPlace.value().getState(level, random, pos);
                    if (state.canSurvive(level, pos) && level.getBlockState(pos).canBeReplaced()) {
                        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }

        return true;
    }
}
