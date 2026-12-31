package com.eightsidedsquare.angling.common.entity.ai;

import com.eightsidedsquare.angling.common.entity.PelicanEntity;
import com.eightsidedsquare.angling.core.ai.AnglingMemoryModuleTypes;
import com.eightsidedsquare.angling.core.tags.AnglingEntityTypeTags;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.util.Unit;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.ActivityData;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;

public class PelicanBrain {
    public static List<ActivityData<PelicanEntity>> getActivities() {
        return List.of(createCoreActivity(), createIdleActivity(), createFightActivity(), createSoarActivity());
    }

    private static BehaviorControl<PelicanEntity> startAttacking() {
        return StartAttacking.create((world, entity) -> entity.getBrain().getMemory(MemoryModuleType.NEAREST_ATTACKABLE));
    }

    private static ActivityData<PelicanEntity> createCoreActivity() {
        return ActivityData.create(
            Activity.CORE,
            0,
            ImmutableList.of(new Swim<>(0.8F), new AnimalPanic<>(2.5F), new LookAtTargetSink(45, 90), new MoveToTargetSink(), startAttacking())
        );
    }

    private static ActivityData<PelicanEntity> createIdleActivity() {
        return ActivityData.create(
            Activity.IDLE,
            ImmutableList.of(
                Pair.of(0, startAttacking()),
                Pair.of(1, new PelicanTradeTask()),
                Pair.of(2, SetEntityLookTargetSometimes.create(EntityTypes.PLAYER, 6.0F, UniformInt.of(30, 60))),
                Pair.of(
                    3,
                    new RunOne<>(
                        ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT),
                        ImmutableList.of(
                            Pair.of(RandomStroll.stroll(1.0F), 1),
                            Pair.of(SetWalkTargetFromLookTarget.create(1.0F, 3), 1),
                            Pair.of(new DoNothing(5, 20), 2),
                            Pair.of(BehaviorBuilder.triggerIf(PelicanEntity::isFlying, (OneShot<PathfinderMob>)RandomStroll.fly(1.0F)), 2)
                        )
                    )
                )
            )
        );
    }

    private static ActivityData<PelicanEntity> createFightActivity() {
        return ActivityData.create(
            Activity.FIGHT,
            0,
            ImmutableList.of(StopAttackingIfTargetInvalid.create(), SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.0F), new PelicanAttackTask(5L)),
            MemoryModuleType.ATTACK_TARGET
        );
    }

    private static ActivityData<PelicanEntity> createSoarActivity() {
        return ActivityData.create(
            Activity.RIDE,
            ImmutableList.of(Pair.of(0, startAttacking()), Pair.of(1, new PelicanEatTask()), Pair.of(2, new PelicanSoarTask())),
            ImmutableSet.of(
                Pair.of(AnglingMemoryModuleTypes.SOARING_COOLDOWN, MemoryStatus.VALUE_ABSENT),
                Pair.of(AnglingMemoryModuleTypes.CAN_TRADE, MemoryStatus.VALUE_ABSENT)
            )
        );
    }

    public static void updateActivities(PelicanEntity entity) {
        Activity activityBeforeReset = (Activity)entity.getBrain().getActiveNonCoreActivity().orElse(null);
        entity.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.RIDE, Activity.IDLE));
        Activity activityAfterReset = (Activity)entity.getBrain().getActiveNonCoreActivity().orElse(null);
        if (Objects.equals(activityBeforeReset, Activity.FIGHT) && !Objects.equals(activityAfterReset, Activity.FIGHT)) {
            entity.getBrain().setMemoryWithExpiry(MemoryModuleType.HAS_HUNTING_COOLDOWN, true, 2400L);
            if (!entity.hasEntityInBeak() && entity.isBeakOpen()) {
                entity.setBeakOpen(false);
            }
        } else if (Objects.equals(activityBeforeReset, Activity.RIDE) && !Objects.equals(activityAfterReset, Activity.RIDE)) {
            entity.getBrain().setMemoryWithExpiry(AnglingMemoryModuleTypes.SOARING_COOLDOWN, Unit.INSTANCE, 1000L);
        }

        if (entity.hasEntityInBeak()
            && entity.getBrain().checkMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryStatus.VALUE_PRESENT)
            && entity.getBrain().checkMemory(AnglingMemoryModuleTypes.CAN_TRADE, MemoryStatus.VALUE_ABSENT)) {
            entity.getBrain().setMemoryWithExpiry(AnglingMemoryModuleTypes.CAN_TRADE, Unit.INSTANCE, (long)entity.getRandom().nextIntBetweenInclusive(600, 1200));
        }
    }

    public static Optional<PositionTracker> getPlayerLookTarget(LivingEntity entity) {
        Optional<Player> optional = entity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER);
        return optional.map(player -> new EntityTracker(player, true));
    }

    public static boolean canPutInBeak(LivingEntity target) {
        return target.is(AnglingEntityTypeTags.HUNTED_BY_PELICAN)
            && (!target.is(AnglingEntityTypeTags.HUNTED_BY_PELICAN_WHEN_BABY) || target.isBaby());
    }
}
