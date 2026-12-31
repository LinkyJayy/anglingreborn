package com.eightsidedsquare.angling.common.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class WanderAroundWaterGoal extends RandomStrollGoal {
    private final PathfinderMob entity;

    public WanderAroundWaterGoal(PathfinderMob mob, double speed) {
        super(mob, speed);
        this.entity = mob;
    }

    public boolean canUse() {
        return super.canUse() && this.entity.isInWater();
    }

    @Nullable
    protected Vec3 getPosition() {
        Vec3 target = super.getPosition();
        return target != null
                && this.entity.level().getFluidState(BlockPos.containing(target)).is(FluidTags.WATER)
            ? target
            : null;
    }
}
