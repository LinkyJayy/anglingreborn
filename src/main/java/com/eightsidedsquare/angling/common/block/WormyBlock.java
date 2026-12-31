package com.eightsidedsquare.angling.common.block;

import com.eightsidedsquare.angling.core.AnglingItems;
import com.eightsidedsquare.angling.core.AnglingParticles;
import com.eightsidedsquare.angling.core.AnglingSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public interface WormyBlock {
    IntegerProperty WORMS = IntegerProperty.create("worms", 1, 3);

    BlockState getDefaultBlockState();

    /** Whether worms can live in or move through a block. */
    static boolean isSoil(BlockState state) {
        return state.is(BlockTags.SUBSTRATE_OVERWORLD);
    }

    default boolean addWorm(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player) {
        if (!stack.is(AnglingItems.WORM) || state.getValue(WORMS) >= 3) {
            return false;
        }

        if (!world.isClientSide()) {
            stack.consume(1, player);
            this.incrementWorms(state, pos, world);
            world.playSound(null, pos, AnglingSounds.ITEM_WORM_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        }

        return true;
    }

    default boolean removeWorm(BlockState state, Level world, BlockPos pos, Player player) {
        if (!player.getMainHandItem().isEmpty()) {
            return false;
        }

        if (!world.isClientSide()) {
            this.decrementWorms(state, pos, world);
            player.addItem(new ItemStack(AnglingItems.WORM));
            world.playSound(null, pos, AnglingSounds.ITEM_WORM_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        }

        return true;
    }

    default void incrementWorms(BlockState state, BlockPos pos, Level world) {
        int worms = state.getValue(WORMS);
        if (worms < 3) {
            world.setBlockAndUpdate(pos, state.setValue(WORMS, worms + 1));
        }
    }

    default void decrementWorms(BlockState state, BlockPos pos, Level world) {
        int worms = state.getValue(WORMS);
        if (worms == 1) {
            world.setBlockAndUpdate(pos, this.getDefaultBlockState());
        } else {
            world.setBlockAndUpdate(pos, state.setValue(WORMS, worms - 1));
        }
    }

    default void appendWormProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WORMS);
    }

    default void tickWorms(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (state.getValue(WORMS) < 3
            && random.nextInt(8) == 0
            && Direction.stream().allMatch(d -> isSoil(world.getBlockState(pos.relative(d))))) {
            this.incrementWorms(state, pos, world);
        }
    }

    default void spawnWormParticles(Level world, BlockPos pos, RandomSource random) {
        if (random.nextInt(8) == 0) {
            BlockPos.MutableBlockPos mutable = pos.mutable();
            mutable.move(Direction.UP);

            while (isSoil(world.getBlockState(mutable))) {
                mutable.move(Direction.UP);
            }

            if (!world.getBlockState(mutable).isRedstoneConductor(world, pos)
                && (world.isRaining() && world.canSeeSky(mutable.above()) || world.getFluidState(mutable).is(FluidTags.WATER))) {
                double x = (double)mutable.getX() + 0.5 + random.nextGaussian() * 0.3F;
                double y = (double)mutable.getY();
                double z = (double)mutable.getZ() + 0.5 + random.nextGaussian() * 0.3F;
                world.addParticle(AnglingParticles.WORM, x, y, z, 0.0, 0.0, 0.0);
            }
        }
    }
}
