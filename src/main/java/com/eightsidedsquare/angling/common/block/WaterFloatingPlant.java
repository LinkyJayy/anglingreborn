package com.eightsidedsquare.angling.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WaterFloatingPlant extends VegetationBlock implements BonemealableBlock {
    protected static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);

    public WaterFloatingPlant(BlockBehaviour.Properties settings) {
        super(settings);
    }

    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    protected boolean mayPlaceOn(BlockState floor, BlockGetter world, BlockPos pos) {
        FluidState fluidState = world.getFluidState(pos);
        FluidState fluidState2 = world.getFluidState(pos.above());
        return fluidState.getType() == Fluids.WATER && fluidState2.getType() == Fluids.EMPTY;
    }

    public boolean isValidBonemealTarget(LevelReader world, BlockPos pos, BlockState state, BonemealSource source) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos offsetPos = pos.relative(d).below();
            if (this.mayPlaceOn(world.getBlockState(offsetPos), world, offsetPos) && world.getBlockState(offsetPos.above()).isAir()) {
                return true;
            }
        }

        return false;
    }

    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return true;
    }

    public boolean isBonemealSuccess(Level world, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    public void performBonemeal(ServerLevel world, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        Direction.Plane.HORIZONTAL.shuffledCopy(random).stream().filter(d -> {
            BlockPos offsetPos = pos.relative(d).below();
            return this.mayPlaceOn(world.getBlockState(offsetPos), world, offsetPos) && world.getBlockState(offsetPos.above()).isAir();
        }).findFirst().ifPresent(d -> {
            BlockPos offsetPos = pos.relative(d);
            world.setBlock(offsetPos, this.asBlock().defaultBlockState(), 3);
        });
    }
}
