package com.eightsidedsquare.angling.common.entity.ai;

import com.eightsidedsquare.angling.common.block.RoeBlock;
import com.eightsidedsquare.angling.common.entity.RoeBlockEntity;
import com.eightsidedsquare.angling.common.entity.util.FishSpawningComponent;
import com.eightsidedsquare.angling.core.AnglingBlocks;
import com.eightsidedsquare.angling.core.AnglingUtil;
import com.mojang.datafixers.util.Pair;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

public class FishLayRoeGoal extends MoveToBlockGoal {
    protected final AbstractFish entity;
    protected final Level world;

    public FishLayRoeGoal(WaterAnimal entity) {
        super(entity, 1.25, 6, 6);
        this.entity = (AbstractFish)entity;
        this.world = entity.level();
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    protected int nextStartTick(PathfinderMob mob) {
        return reducedTickDelay(20 + mob.getRandom().nextInt(20));
    }

    public double acceptedDistance() {
        return 0.0;
    }

    public void tick() {
        super.tick();
        FishSpawningComponent component = FishSpawningComponent.get(this.entity);
        this.entity
            .getLookControl()
            .setLookAt(
                (double)this.blockPos.getX() + 0.5,
                (double)this.blockPos.getY() + 0.5,
                (double)this.blockPos.getZ() + 0.5,
                (float)this.entity.getHeadRotSpeed(),
                (float)this.entity.getMaxHeadXRot()
            );
        if (this.tryTicks % 5 == 0
            && new Vec3(
                        (double)this.blockPos.getX() + 0.5, (double)this.blockPos.getY() + 0.5, (double)this.blockPos.getZ() + 0.5
                    )
                    .distanceTo(this.entity.position())
                < 1.0
            && this.noAlgaeNearby(this.world, this.blockPos)) {
            component.setCarryingRoe(false);
            this.world.setBlock(this.blockPos.above(), AnglingBlocks.ROE.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true), 3);
            if (this.world.getBlockEntity(this.blockPos.above()) instanceof RoeBlockEntity roeBlockEntity && component.getMateData() != null) {
                roeBlockEntity.setParentsData(AnglingUtil.entityToNbt(this.entity, true), component.getMateData().copy());
                roeBlockEntity.setEntityType(this.entity.getType());
                Pair<Integer, Integer> colors = RoeBlock.getRoeColor(this.entity);
                roeBlockEntity.setColors(colors.getFirst(), colors.getSecond());
            }

            this.stop();
        } else if (this.blockPos.closerToCenterThan(this.entity.position(), 2.0)) {
            this.entity
                .getMoveControl()
                .setWantedPosition(
                    (double)this.blockPos.getX() + 0.5,
                    (double)this.blockPos.getY(),
                    (double)this.blockPos.getZ() + 0.5,
                    this.speedModifier
                );
        }
    }

    public boolean canUse() {
        FishSpawningComponent component = FishSpawningComponent.get(this.entity);
        return super.canUse() && component.isCarryingRoe() && component.getMateData() != null;
    }

    public boolean canContinueToUse() {
        return super.canContinueToUse() && FishSpawningComponent.get(this.entity).isCarryingRoe();
    }

    protected boolean noAlgaeNearby(LevelReader world, BlockPos pos) {
        int r = 3;

        for (BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-r, -r, -r), pos.offset(r, r, r))) {
            if (world.getBlockState(blockPos).is(AnglingBlocks.ALGAE)) {
                return false;
            }
        }

        return true;
    }

    protected boolean isValidTarget(LevelReader world, BlockPos pos) {
        BlockPos abovePos = pos.above();
        return world.getBlockState(pos).isFaceSturdy(world, pos, Direction.UP)
            && world.getFluidState(abovePos).is(Fluids.WATER)
            && world.getBlockState(abovePos).is(Blocks.WATER)
            && this.noAlgaeNearby(world, abovePos);
    }
}
