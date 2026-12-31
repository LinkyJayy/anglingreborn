package com.eightsidedsquare.angling.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class OystersBlock extends Block implements SimpleWaterloggedBlock, FilterFeeder {
    private static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final IntegerProperty TIMES_FED = IntegerProperty.create("times_fed", 0, 4);
    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 7.0, 16.0);

    public OystersBlock(BlockBehaviour.Properties settings) {
        super(settings);
        this.registerDefaultState((BlockState)(this.defaultBlockState().setValue(WATERLOGGED, true)).setValue(TIMES_FED, 0));
    }

    public BlockState updateShape(
        BlockState state,
        LevelReader world,
        ScheduledTickAccess ticks,
        BlockPos pos,
        Direction direction,
        BlockPos neighborPos,
        BlockState neighborState,
        RandomSource random
    ) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }

        return !this.canSurvive(state, world, pos)
            ? Blocks.AIR.defaultBlockState()
            : super.updateShape(state, world, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
        boolean bl = fluidState.getType() == Fluids.WATER;
        return this.defaultBlockState().setValue(WATERLOGGED, bl);
    }

    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
    }

    public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockState belowState = world.getBlockState(belowPos);
        return Block.isFaceFull(belowState.getBlockSupportShape(world, belowPos), Direction.UP);
    }

    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED, TIMES_FED);
    }

    private void setTimesFed(int timesFed, BlockPos pos, BlockState state, ServerLevel world) {
        world.setBlock(pos, state.setValue(TIMES_FED, timesFed), 3);
    }

    @Override
    public void onFeed(BlockPos pos, BlockState state, ServerLevel world) {
        int timesFed = state.getValue(TIMES_FED);
        if (timesFed == 4) {
            Direction.Plane.HORIZONTAL
                .shuffledCopy(world.getRandom())
                .stream()
                .filter(
                    d -> world.getFluidState(pos.relative(d)).is(Fluids.WATER)
                            && world.getBlockState(pos.relative(d)).is(Blocks.WATER)
                            && this.canSurvive(world.getBlockState(pos.relative(d)), world, pos.relative(d))
                )
                .findFirst()
                .ifPresent(d -> {
                    world.setBlock(pos.relative(d), this.asBlock().defaultBlockState(), 3);
                    this.setTimesFed(0, pos, state, world);
                    this.createFedParticles(5, pos, world);
                });
        } else {
            this.setTimesFed(timesFed + 1, pos, state, world);
            this.createFedParticles(1, pos, world);
        }
    }
}
