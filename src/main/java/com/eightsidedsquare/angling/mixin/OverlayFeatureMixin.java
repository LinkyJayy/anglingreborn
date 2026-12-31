package com.eightsidedsquare.angling.mixin;

import com.eightsidedsquare.angling.common.block.StarfishBlock;
import com.eightsidedsquare.angling.core.AnglingBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.OverlayFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Decorates every coral block placed by the vanilla coral features, which all share one decoration feature. */
@Mixin(OverlayFeature.class)
public abstract class OverlayFeatureMixin {
    @Unique
    private static final ResourceKey<Feature> ANGLING$CORAL_DECORATION = ResourceKey.create(
        Registries.FEATURE, Identifier.withDefaultNamespace("coral/block_decoration")
    );

    @Inject(method = "place", at = @At("RETURN"))
    private void angling$decorateCoral(
        WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin, CallbackInfoReturnable<Boolean> cir
    ) {
        if (level.getBlockState(origin).is(BlockTags.CORAL_BLOCKS)
            && (Object)this == level.registryAccess().lookupOrThrow(Registries.FEATURE).getValue(ANGLING$CORAL_DECORATION)) {
            for (Direction direction : Direction.values()) {
                BlockPos pos = origin.relative(direction);
                if (random.nextFloat() < 0.0125F && angling$canPlace(pos, level)) {
                    level.setBlock(pos, AnglingBlocks.STARFISH.defaultBlockState().setValue(BlockStateProperties.FACING, direction), 2);
                    StarfishBlock.randomize(level, pos, random);
                }
            }

            BlockPos above = origin.above();
            if (random.nextFloat() < 0.025F && angling$canPlace(above, level)) {
                Block block = random.nextBoolean() ? AnglingBlocks.URCHIN : AnglingBlocks.ANEMONE;
                level.setBlock(above, block.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true), 2);
            }
        }
    }

    @Unique
    private static boolean angling$canPlace(BlockPos pos, WorldGenLevel level) {
        BlockState state = level.getBlockState(pos);
        return state.is(BlockTags.CORALS) || state.is(BlockTags.WALL_CORALS) || state.is(Blocks.WATER);
    }
}
