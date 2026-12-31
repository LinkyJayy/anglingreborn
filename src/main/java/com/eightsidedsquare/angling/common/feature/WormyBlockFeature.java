package com.eightsidedsquare.angling.common.feature;

import com.eightsidedsquare.angling.common.block.WormyBlock;
import com.eightsidedsquare.angling.core.AnglingBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Turns a fully buried dirt or mud block just below the surface into its wormy variant. */
public record WormyBlockFeature() implements Feature {
    public static final MapCodec<WormyBlockFeature> CODEC = MapCodec.unit(new WormyBlockFeature());

    @Override
    public MapCodec<WormyBlockFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        int y = level.getHeight(Heightmap.Types.OCEAN_FLOOR, origin.getX(), origin.getZ());
        BlockPos pos = new BlockPos(origin.getX(), y - 2, origin.getZ());
        if (!Direction.stream().allMatch(direction -> WormyBlock.isSoil(level.getBlockState(pos.relative(direction))))) {
            return false;
        }

        BlockState state = level.getBlockState(pos);
        Block wormyBlock;
        if (state.is(Blocks.DIRT)) {
            wormyBlock = AnglingBlocks.WORMY_DIRT;
        } else if (state.is(Blocks.MUD)) {
            wormyBlock = AnglingBlocks.WORMY_MUD;
        } else {
            return false;
        }

        int worms = random.nextIntBetweenInclusive(1, 3);
        level.setBlock(pos, wormyBlock.defaultBlockState().setValue(WormyBlock.WORMS, worms), Block.UPDATE_CLIENTS);
        return true;
    }
}
