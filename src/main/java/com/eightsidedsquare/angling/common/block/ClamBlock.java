package com.eightsidedsquare.angling.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class ClamBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock, FilterFeeder {
    private static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape X_SHAPE = Block.box(5.5, 0.0, 4.0, 10.5, 2.0, 12.0);
    private static final VoxelShape Z_SHAPE = Block.box(4.0, 0.0, 5.5, 12.0, 2.0, 10.5);

    public ClamBlock(BlockBehaviour.Properties settings) {
        super(settings);
        this.registerDefaultState((BlockState)(this.defaultBlockState().setValue(FACING, Direction.NORTH)).setValue(WATERLOGGED, true));
    }

    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
        boolean bl = fluidState.getType() == Fluids.WATER;
        return (BlockState)(this.defaultBlockState().setValue(WATERLOGGED, bl)).setValue(FACING, ctx.getHorizontalDirection().getOpposite());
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

    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
    }

    public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockState belowState = world.getBlockState(belowPos);
        return Block.isFaceFull(belowState.getBlockSupportShape(world, belowPos), Direction.UP);
    }

    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        Vec3 offset = state.getOffset(pos);
        return ((state.getValue(FACING)).getAxis().equals(Direction.Axis.X) ? X_SHAPE : Z_SHAPE)
            .move(offset.x(), offset.y(), offset.z());
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    @Override
    public void onFeed(BlockPos pos, BlockState state, ServerLevel world) {
        if (state.getValue(WATERLOGGED) && world.getRandom().nextFloat() < 0.25F) {
            Direction.Plane.HORIZONTAL
                .shuffledCopy(world.getRandom())
                .stream()
                .filter(
                    d -> world.getFluidState(pos.relative(d)).is(FluidTags.WATER)
                            && world.getBlockState(pos.relative(d)).is(Blocks.WATER)
                            && this.canSurvive(world.getBlockState(pos.relative(d)), world, pos.relative(d))
                )
                .findFirst()
                .ifPresent(
                    d -> {
                        world.setBlockAndUpdate(
                            pos.relative(d), this.defaultBlockState().setValue(FACING, Direction.Plane.HORIZONTAL.getRandomDirection(world.getRandom()))
                        );
                        this.createFedParticles(5, pos, world);
                    }
                );
        }
    }
}
