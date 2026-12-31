package com.eightsidedsquare.angling.common.block;

import com.eightsidedsquare.angling.common.entity.util.FishSpawningComponent;
import com.eightsidedsquare.angling.core.AnglingBlocks;
import com.eightsidedsquare.angling.core.AnglingParticles;
import com.eightsidedsquare.angling.core.tags.AnglingBlockTags;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.MultifaceSpreadeableBlock;
import net.minecraft.world.level.block.MultifaceSpreader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

public class AlgaeBlock extends MultifaceSpreadeableBlock implements BonemealableBlock {
    private final MultifaceSpreader grower;

    public AlgaeBlock(BlockBehaviour.Properties settings) {
        super(settings);
        this.registerDefaultState(super.defaultBlockState().setValue(WATERLOGGED, true));
        this.grower = new MultifaceSpreader(new AlgaeBlock.GrowChecker(this));
    }

    public boolean isValidBonemealTarget(LevelReader world, BlockPos pos, BlockState state, BonemealSource source) {
        return this.canGrow(world, pos, state);
    }

    public boolean canGrow(BlockGetter world, BlockPos pos, BlockState state) {
        return state.getValue(WATERLOGGED)
            && Direction.stream().anyMatch(direction -> this.grower.canSpreadInAnyDirection(state, world, pos, direction.getOpposite()));
    }

    public boolean isBonemealSuccess(Level world, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    public void performBonemeal(ServerLevel world, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        while (this.canGrow(world, pos, state)) {
            this.grower.spreadFromRandomFaceTowardRandomDirection(state, world, pos, random);
        }
    }

    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState state = super.getStateForPlacement(ctx);
        return state != null
            ? state.setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).getType().equals(Fluids.WATER))
            : null;
    }

    public boolean propagatesSkylightDown(BlockState state) {
        return state.getFluidState().isEmpty();
    }

    public MultifaceSpreader getSpreader() {
        return this.grower;
    }

    public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (this.canGrow(world, pos, state)) {
            world.getEntitiesOfClass(AbstractFish.class, new AABB(pos).inflate(5.0), fish -> FishSpawningComponent.get(fish).wasFed())
                .stream()
                .findFirst()
                .ifPresent(fish -> {
                    FishSpawningComponent.get(fish).setWasFed(false);
                    this.performBonemeal(world, random, pos, state, BonemealSource.INTERACTION);
                });
        }

        if (state.getValue(WATERLOGGED)) {
            int attempts = random.nextIntBetweenInclusive(10, 30);
            int range = 6;

            for (int i = 0; i < attempts; i++) {
                BlockPos testPos = new BlockPos(
                    pos.getX() + (int)(random.nextGaussian() * (double)range),
                    pos.getY() + (int)(random.nextGaussian() * (double)range),
                    pos.getZ() + (int)(random.nextGaussian() * (double)range)
                );
                if (world.getBlockState(testPos).is(AnglingBlockTags.FILTER_FEEDERS) && world.getFluidState(testPos).is(FluidTags.WATER)) {
                    if (world.getBlockState(testPos).getBlock() instanceof FilterFeeder filterFeeder) {
                        filterFeeder.onFeed(testPos, world.getBlockState(testPos), world);
                    }

                    deteriorate(pos, world);
                }
            }
        }
    }

    public static void deteriorate(BlockPos pos, Level world) {
        BlockState state = world.getBlockState(pos);
        if (state.is(AnglingBlocks.ALGAE)) {
            List<Direction> faces = Util.toShuffledList(MultifaceBlock.availableFaces(state).stream(), world.getRandom());
            if (!faces.isEmpty()) {
                faces.remove(0);
            }

            if (!faces.isEmpty()) {
                BlockState newState = state.getBlock().defaultBlockState().setValue(WATERLOGGED, state.getValue(WATERLOGGED));

                for (Direction d : faces) {
                    newState = newState.setValue(MultifaceBlock.getFaceProperty(d), true);
                }

                world.setBlockAndUpdate(pos, newState);
            } else {
                world.setBlockAndUpdate(pos, (state.getValue(WATERLOGGED) ? Blocks.WATER : Blocks.AIR).defaultBlockState());
            }
        }
    }

    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        super.animateTick(state, world, pos, random);
        if (state.getValue(WATERLOGGED) && random.nextIntBetweenInclusive(0, 5) == 0) {
            double x = random.nextGaussian() + (double)pos.getX();
            double y = random.nextGaussian() + (double)pos.getY();
            double z = random.nextGaussian() + (double)pos.getZ();
            if (world.getBlockState(BlockPos.containing(x, y, z)).getFluidState().is(FluidTags.WATER)) {
                double velocityX = random.nextGaussian() * 0.01;
                double velocityY = random.nextGaussian() * 0.01;
                double velocityZ = random.nextGaussian() * 0.01;
                world.addParticle(AnglingParticles.ALGAE, x, y, z, velocityX, velocityY, velocityZ);
            }
        }
    }

    static class GrowChecker extends MultifaceSpreader.DefaultSpreaderConfig {
        public GrowChecker(MultifaceBlock lichen) {
            super(lichen);
        }

        protected boolean stateCanBeReplaced(BlockGetter world, BlockPos pos, BlockPos growPos, Direction direction, BlockState state) {
            return state.is(this.block) || state.is(Blocks.WATER) && state.getFluidState().isSource();
        }
    }
}
