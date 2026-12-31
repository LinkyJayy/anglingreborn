package com.eightsidedsquare.angling.common.entity.ai;

import com.eightsidedsquare.angling.common.entity.util.FishSpawningComponent;
import com.eightsidedsquare.angling.core.AnglingUtil;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import org.jspecify.annotations.Nullable;

public class FishMateGoal extends Goal {
    private final AbstractFish entity;
    @Nullable
    private AbstractFish mate;
    private final Level world;
    private static final TargetingConditions VALID_MATE_PREDICATE = TargetingConditions.forNonCombat().range(8.0).ignoreLineOfSight();

    public FishMateGoal(WaterAnimal entity) {
        this.entity = (AbstractFish)entity;
        this.world = entity.level();
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    public void tick() {
        if (this.mate != null) {
            this.entity.getLookControl().setLookAt(this.mate, (float)this.entity.getHeadRotSpeed(), (float)this.entity.getMaxHeadXRot());
            this.entity.getNavigation().moveTo(this.mate.getX(), this.mate.getY(), this.mate.getZ(), 2.0);
            if ((double)this.entity.distanceTo(this.mate) < 1.5) {
                FishSpawningComponent component = FishSpawningComponent.get(this.entity);
                FishSpawningComponent mateComponent = FishSpawningComponent.get(this.mate);
                component.setLoveTicks(0);
                mateComponent.setLoveTicks(0);
                component.setLoveCooldown(3000);
                mateComponent.setLoveCooldown(3000);
                component.createHeartParticles();
                component.setCarryingRoe(true);
                component.setMateData(AnglingUtil.entityToNbt(this.mate, true));
                if (this.world instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(GameRules.MOB_DROPS)) {
                    ExperienceOrb.award(serverLevel, this.entity.position(), this.entity.getRandom().nextInt(7) + 1);
                }
            }
        }
    }

    public boolean canContinueToUse() {
        return this.mate != null && this.mate.isAlive()
            ? this.entity.isInWater() && this.mate.isInWater() && this.canBeBred(this.entity) && this.canBeBred(this.mate)
            : false;
    }

    public boolean canUse() {
        if (this.canBeBred(this.entity) && this.entity.isInWater()) {
            this.mate = this.findMate();
            return this.mate != null;
        } else {
            return false;
        }
    }

    private boolean canBeBred(AbstractFish fishEntity) {
        FishSpawningComponent component = FishSpawningComponent.get(fishEntity);
        return component.isInLove() && !component.isCarryingRoe() && !component.hasCooldown();
    }

    @Nullable
    private AbstractFish findMate() {
        List<? extends AbstractFish> list = this.world instanceof ServerLevel serverLevel ? serverLevel
            .getNearbyEntities(this.entity.getClass(), VALID_MATE_PREDICATE, this.entity, this.entity.getBoundingBox().inflate(16.0)) : List.of();
        double d = 16.0;
        AbstractFish fishEntity = null;

        for (AbstractFish testFishEntity : list) {
            if (this.canBeBred(testFishEntity)
                && (double)this.entity.distanceTo(testFishEntity) < d
                && testFishEntity.getType().equals(this.entity.getType())) {
                fishEntity = testFishEntity;
                d = (double)this.entity.distanceTo(testFishEntity);
            }
        }

        return fishEntity;
    }
}
