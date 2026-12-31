package com.eightsidedsquare.angling.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MudBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class WormyMudBlock extends MudBlock implements WormyBlock {
    public WormyMudBlock(BlockBehaviour.Properties settings) {
        super(settings);
        this.registerDefaultState(this.defaultBlockState().setValue(WORMS, 1));
    }

    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(WORMS) < 3;
    }

    public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        this.tickWorms(state, world, pos, random);
    }

    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        this.spawnWormParticles(world, pos, random);
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        this.appendWormProperties(builder);
    }

    @Override
    public BlockState getDefaultBlockState() {
        return Blocks.MUD.defaultBlockState();
    }

    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return this.addWorm(stack, state, world, pos, player) ? InteractionResult.SUCCESS : super.useItemOn(stack, state, world, pos, player, hand, hit);
    }

    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        return this.removeWorm(state, world, pos, player) ? InteractionResult.SUCCESS : super.useWithoutItem(state, world, pos, player, hit);
    }
}
