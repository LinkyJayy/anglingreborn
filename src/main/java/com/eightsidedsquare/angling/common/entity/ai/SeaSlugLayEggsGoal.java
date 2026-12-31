package com.eightsidedsquare.angling.common.entity.ai;

import com.eightsidedsquare.angling.common.entity.SeaSlugEggsBlockEntity;
import com.eightsidedsquare.angling.common.entity.SeaSlugEntity;
import com.eightsidedsquare.angling.core.AnglingBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

public class SeaSlugLayEggsGoal extends MoveToBlockGoal {
    protected final SeaSlugEntity entity;
    protected final Level world;

    public SeaSlugLayEggsGoal(SeaSlugEntity entity) {
        super(entity, 1.25, 6, 6);
        this.entity = entity;
        this.world = entity.level();
    }

    public void tick() {
        super.tick();
        this.entity
            .getLookControl()
            .setLookAt(
                (double)this.blockPos.getX() + 0.5,
                (double)this.blockPos.getY() + 0.5,
                (double)this.blockPos.getZ() + 0.5,
                (float)this.entity.getHeadRotSpeed(),
                (float)this.entity.getMaxHeadXRot()
            );
        if (new Vec3(
                    (double)this.blockPos.getX() + 0.5, (double)this.blockPos.getY() + 1.5, (double)this.blockPos.getZ() + 0.5
                )
                .distanceTo(this.entity.position())
            < 1.0) {
            this.entity.setHasEggs(false);
            this.world
                .setBlock(this.blockPos.above(), AnglingBlocks.SEA_SLUG_EGGS.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true), 3);
            if (this.world.getBlockEntity(this.blockPos.above()) instanceof SeaSlugEggsBlockEntity eggsBlockEntity && this.entity.getMateData() != null) {
                eggsBlockEntity.setParentsData(this.entity.writeMateData(new CompoundTag()), this.entity.getMateData().copy());
                eggsBlockEntity.setColor(this.entity.getBaseColor());
            }
        }
    }

    protected int nextStartTick(PathfinderMob mob) {
        return reducedTickDelay(20 + mob.getRandom().nextInt(20));
    }

    public double acceptedDistance() {
        return 0.0;
    }

    public boolean canUse() {
        return super.canUse() && this.entity.hasEggs() && this.entity.getMateData() != null;
    }

    public boolean canContinueToUse() {
        return super.canContinueToUse() && this.entity.hasEggs();
    }

    protected boolean isValidTarget(LevelReader world, BlockPos pos) {
        BlockPos abovePos = pos.above();
        BlockState aboveState = world.getBlockState(abovePos);
        BlockState state = world.getBlockState(pos);
        return state.is(BlockTags.CORAL_BLOCKS)
            && aboveState.is(Blocks.WATER)
            && aboveState.getFluidState().is(Fluids.WATER);
    }
}
