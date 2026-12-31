package com.eightsidedsquare.angling.common.feature;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.material.Fluids;

/** Scatters a block over the ocean floor, waterlogging it where it ends up in water. */
public record WaterloggablePatchFeature(Holder<BlockStateProvider> toPlace) implements Feature {
    public static final MapCodec<WaterloggablePatchFeature> CODEC = BlockStateProvider.CODEC
        .fieldOf("to_place")
        .xmap(WaterloggablePatchFeature::new, WaterloggablePatchFeature::toPlace);
    private static final int RANGE = 6;

    @Override
    public MapCodec<WaterloggablePatchFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        boolean placed = false;
        int count = random.nextIntBetweenInclusive(16, 32);

        for (int i = 0; i < count; i++) {
            int x = origin.getX() + random.nextInt(RANGE) - random.nextInt(RANGE);
            int z = origin.getZ() + random.nextInt(RANGE) - random.nextInt(RANGE);
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z), z);
            BlockState state = this.toPlace.value().getState(level, random, pos);
            if (state.canSurvive(level, pos)
                && !level.getBlockState(pos.above()).is(Blocks.TALL_SEAGRASS)
                && !level.getBlockState(pos.below()).is(BlockTags.ICE)) {
                if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
                    state = state.setValue(BlockStateProperties.WATERLOGGED, level.getFluidState(pos).is(Fluids.WATER));
                }

                level.setBlock(pos, state, Block.UPDATE_CLIENTS);
                placed = true;
            }
        }

        return placed;
    }
}
