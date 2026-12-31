package com.eightsidedsquare.angling.common.entity.ai;

import com.eightsidedsquare.angling.common.entity.SeaSlugEntity;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import org.jspecify.annotations.Nullable;

public class SeaSlugMateGoal extends Goal {
    protected final SeaSlugEntity entity;
    protected final Level world;
    @Nullable
    protected SeaSlugEntity mate;
    private static final TargetingConditions VALID_MATE_PREDICATE = TargetingConditions.forNonCombat().range(8.0).ignoreLineOfSight();

    public SeaSlugMateGoal(SeaSlugEntity entity) {
        this.entity = entity;
        this.world = entity.level();
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    public void tick() {
        if (this.mate != null) {
            this.entity.getLookControl().setLookAt(this.mate, (float)this.entity.getHeadRotSpeed(), (float)this.entity.getMaxHeadXRot());
            this.entity.getNavigation().moveTo(this.mate.getX(), this.mate.getY(), this.mate.getZ(), 2.0);
            if ((double)this.entity.distanceTo(this.mate) < 1.5) {
                this.entity.setLoveTicks(0);
                this.mate.setLoveTicks(0);
                this.entity.setLoveCooldown(3000);
                this.mate.setLoveCooldown(3000);
                this.entity.createHeartParticles();
                this.entity.setHasEggs(true);
                this.mate.setHasEggs(true);
                this.entity.setMateData(this.mate.writeMateData(new CompoundTag()));
                this.mate.setMateData(this.entity.writeMateData(new CompoundTag()));
                if (this.world instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(GameRules.MOB_DROPS)) {
                    ExperienceOrb.award(serverLevel, this.entity.position(), this.entity.getRandom().nextInt(7) + 1);
                }
            }
        }
    }

    public boolean canContinueToUse() {
        return this.mate != null && this.mate.isAlive() ? this.canBeBred(this.entity) && this.canBeBred(this.mate) : false;
    }

    public boolean canUse() {
        if (!this.canBeBred(this.entity)) {
            return false;
        } else {
            this.mate = this.findMate();
            return this.mate != null;
        }
    }

    private boolean canBeBred(SeaSlugEntity entity) {
        return !entity.hasEggs() && entity.isInLove() && entity.isInWater();
    }

    @Nullable
    private SeaSlugEntity findMate() {
        List<? extends SeaSlugEntity> list = this.world instanceof ServerLevel serverLevel ? serverLevel
            .getNearbyEntities(this.entity.getClass(), VALID_MATE_PREDICATE, this.entity, this.entity.getBoundingBox().inflate(16.0)) : List.of();
        double d = 16.0;
        SeaSlugEntity mate = null;

        for (SeaSlugEntity testMate : list) {
            if (this.canBeBred(testMate) && (double)this.entity.distanceTo(testMate) < d && testMate.getType().equals(this.entity.getType())) {
                mate = testMate;
                d = (double)this.entity.distanceTo(testMate);
            }
        }

        return mate;
    }
}
