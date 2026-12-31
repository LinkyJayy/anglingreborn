package com.eightsidedsquare.angling.common.block;

import com.eightsidedsquare.angling.common.entity.StarfishBlockEntity;
import com.eightsidedsquare.angling.core.AnglingBlocks;
import com.eightsidedsquare.angling.core.tags.AnglingBlockTags;
import com.google.common.collect.ImmutableList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class StarfishBlock extends DirectionalBlock implements EntityBlock, SimpleWaterloggedBlock {
    private final boolean dead;
    private static final ImmutableList<Integer> COLORS = ImmutableList.of(14703152, 14725936, 8642608, 14692400, 14692435, 3168736, 13291245, 4274260);
    private static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape DOWN_SHAPE = Block.box(3.0, 14.0, 3.0, 13.0, 16.0, 13.0);
    private static final VoxelShape UP_SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 2.0, 13.0);
    private static final VoxelShape EAST_SHAPE = Block.box(0.0, 3.0, 3.0, 2.0, 13.0, 13.0);
    private static final VoxelShape WEST_SHAPE = Block.box(14.0, 3.0, 3.0, 16.0, 13.0, 13.0);
    private static final VoxelShape SOUTH_SHAPE = Block.box(3.0, 3.0, 0.0, 13.0, 13.0, 2.0);
    private static final VoxelShape NORTH_SHAPE = Block.box(3.0, 3.0, 14.0, 13.0, 13.0, 16.0);

    public StarfishBlock(BlockBehaviour.Properties settings, boolean dead) {
        super(settings);
        this.dead = dead;
        this.registerDefaultState((BlockState)(this.defaultBlockState().setValue(FACING, Direction.NORTH)).setValue(WATERLOGGED, true));
    }

    public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (!this.dead && state.getValue(WATERLOGGED)) {
            Direction.allShuffled(random)
                .stream()
                .filter(
                    d -> world.getBlockState(pos.relative(d)).is(AnglingBlockTags.STARFISH_FOOD)
                            && world.getFluidState(pos).is(FluidTags.WATER)
                )
                .findFirst()
                .ifPresent(d -> {
                    BlockPos childPos = pos.relative(d);
                    world.destroyBlock(childPos, false);
                    this.createChild(childPos, pos, world, random);
                });
        }
    }

    private void createChild(BlockPos childPos, BlockPos pos, ServerLevel world, RandomSource random) {
        Direction.allShuffled(random)
            .stream()
            .filter(direction -> this.canSurvive(this.defaultBlockState().setValue(FACING, direction.getOpposite()), world, childPos))
            .findFirst()
            .ifPresent(
                direction -> {
                    world.setBlock(childPos, this.asBlock().defaultBlockState().setValue(FACING, direction.getOpposite()), 3);
                    if (random.nextFloat() < 0.1F) {
                        randomize(world, childPos, random);
                    } else if (world.getBlockEntity(pos) instanceof StarfishBlockEntity entity
                        && world.getBlockEntity(childPos) instanceof StarfishBlockEntity childEntity) {
                        childEntity.setColor(entity.getColor());
                        childEntity.setRainbow(entity.isRainbow());
                    }

                    world.sendParticles(
                        ParticleTypes.HAPPY_VILLAGER,
                        (double)pos.getX() + 0.5,
                        (double)pos.getY() + 0.5,
                        (double)pos.getZ() + 0.5,
                        5,
                        0.25,
                        0.25,
                        0.25,
                        0.0
                    );
                }
            );
    }

    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (!this.dead && !world.isClientSide() && !stack.has(DataComponents.BLOCK_ENTITY_DATA)) {
            randomize(world, pos, world.getRandom());
        }
    }

    public static void randomize(LevelAccessor world, BlockPos pos, RandomSource random) {
        if (world.getBlockEntity(pos) instanceof StarfishBlockEntity entity) {
            entity.setRandomRotation(random.nextDouble() * 360.0 - 180.0);
            if ((double)random.nextFloat() < 0.001) {
                entity.setColor(16777215);
                entity.setRainbow(true);
            } else {
                entity.setColor(getRandomColor(random));
                entity.setRainbow(false);
            }
        }
    }

    private static int getRandomColor(RandomSource random) {
        return Util.getRandom(COLORS, random);
    }

    public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean notify) {
        randomize(world, pos, world.getRandom());
        if (this.shouldDie(state, world, pos)) {
            world.scheduleTick(pos, this, 60 + world.getRandom().nextInt(40));
        }

        super.onPlace(state, world, pos, oldState, notify);
    }

    public boolean isDead() {
        return this.dead;
    }

    private boolean shouldDie(BlockState state, LevelReader world, BlockPos pos) {
        return !this.dead
            && !state.getFluidState().is(FluidTags.WATER)
            && Direction.stream().noneMatch(d -> world.getFluidState(pos.relative(d)).is(FluidTags.WATER));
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

        if (!this.canSurvive(state, world, pos)) {
            return Blocks.AIR.defaultBlockState();
        } else {
            if (this.shouldDie(state, world, pos)) {
                ticks.scheduleTick(pos, this, 60 + random.nextInt(40));
            }

            return super.updateShape(state, world, ticks, pos, direction, neighborPos, neighborState, random);
        }
    }

    public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (!this.dead && !state.getFluidState().is(FluidTags.WATER)) {
            double rotation = world.getRandom().nextDouble() * 360.0 - 180.0;
            if (world.getBlockEntity(pos) instanceof StarfishBlockEntity entity) {
                rotation = entity.getRandomRotation();
            }

            world.setBlockAndUpdate(pos, AnglingBlocks.DEAD_STARFISH.withPropertiesOf(state));
            if (world.getBlockEntity(pos) instanceof StarfishBlockEntity entity) {
                entity.setRandomRotation(rotation);
            }
        }
    }

    public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        Direction d = (state.getValue(FACING)).getOpposite();
        BlockPos facingPos = pos.relative(d);
        BlockState facingState = world.getBlockState(facingPos);
        return Block.isFaceFull(facingState.getBlockSupportShape(world, facingPos), d.getOpposite());
    }

    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case UP -> UP_SHAPE;
            case DOWN -> DOWN_SHAPE;
            case NORTH -> NORTH_SHAPE;
            case EAST -> EAST_SHAPE;
            case WEST -> WEST_SHAPE;
            case SOUTH -> SOUTH_SHAPE;
        };
    }

    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
        boolean bl = fluidState.getType() == Fluids.WATER;
        return (BlockState)(this.defaultBlockState().setValue(WATERLOGGED, bl)).setValue(FACING, ctx.getClickedFace());
    }

    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StarfishBlockEntity(pos, state);
    }
}
