package com.eightsidedsquare.angling.common.entity.ai;

import com.eightsidedsquare.angling.common.entity.PelicanEntity;
import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class PelicanAttackTask extends Behavior<PelicanEntity> {
    private final long interval;
    private PelicanAttackTask.Phase phase;
    private int catchingTicks;

    public PelicanAttackTask(long interval) {
        super(
            ImmutableMap.of(
                MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED, MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT, MemoryModuleType.ATTACK_COOLING_DOWN, MemoryStatus.VALUE_ABSENT
            )
        );
        this.interval = interval;
        this.phase = PelicanAttackTask.Phase.DONE;
    }

    protected LivingEntity getTarget(PelicanEntity entity) {
        return (LivingEntity)entity.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
    }

    protected boolean hasValidTarget(PelicanEntity entity) {
        LivingEntity target = this.getTarget(entity);
        return target != null ? target.isAlive() : false;
    }

    protected void start(ServerLevel world, PelicanEntity entity, long time) {
        this.phase = PelicanAttackTask.Phase.MOVE_TO_TARGET;
        this.catchingTicks = 0;
    }

    protected void tick(ServerLevel world, PelicanEntity entity, long time) {
        LivingEntity target = this.getTarget(entity);
        if (target != null) {
            switch (this.phase) {
                case MOVE_TO_TARGET:
                    if (this.shouldDive(target, entity)) {
                        entity.push(0.0, -0.1, 0.0);
                        entity.setDiving(true);
                    } else {
                        entity.setDiving(false);
                        if (entity.isInWater()) {
                            entity.push(0.0, 0.15F, 0.0);
                        }
                    }

                    BehaviorUtils.lookAtEntity(entity, target);
                    if (target.distanceTo(entity) < 1.5F && PelicanBrain.canPutInBeak(target) && !entity.hasEntityInBeak()) {
                        this.phase = PelicanAttackTask.Phase.CATCHING;
                        entity.setBeakOpen(true);
                        target.setDeltaMovement(target.position().vectorTo(entity.position().add(0.0, 0.5, 0.0)).normalize().scale(0.75));
                    } else if (!PelicanBrain.canPutInBeak(target) && entity.isWithinMeleeAttackRange(target)) {
                        this.attack(target, entity, world, time);
                    }
                    break;
                case CATCHING:
                    if (this.catchingTicks++ >= 4) {
                        this.phase = PelicanAttackTask.Phase.DONE;
                        entity.setEntityInBeak(target);
                        target.discard();
                        entity.getBrain().setMemoryWithExpiry(MemoryModuleType.ATTACK_COOLING_DOWN, true, this.interval);
                    }
                case DONE:
            }
        }
    }

    protected boolean shouldDive(LivingEntity target, PelicanEntity entity) {
        return target.isInWater()
            && entity.isFlying()
            && entity.getY() > target.getY() + 0.5
            && entity.position().multiply(1.0, 0.0, 1.0).distanceTo(target.position().multiply(1.0, 0.0, 1.0)) < 1.5;
    }

    protected void attack(LivingEntity target, PelicanEntity entity, ServerLevel world, long time) {
        if (entity.doHurtTarget(world, target)) {
            entity.getBrain().setMemoryWithExpiry(MemoryModuleType.ATTACK_COOLING_DOWN, true, this.interval);
            this.doStop(world, entity, time);
        }
    }

    protected void stop(ServerLevel world, PelicanEntity entity, long time) {
        entity.setDiving(false);
    }

    protected boolean checkExtraStartConditions(ServerLevel world, PelicanEntity entity) {
        return this.hasValidTarget(entity) && !entity.hasEntityInBeak();
    }

    protected boolean canStillUse(ServerLevel world, PelicanEntity entity, long time) {
        return this.phase != PelicanAttackTask.Phase.DONE
            && entity.getBrain().checkMemory(MemoryModuleType.ATTACK_COOLING_DOWN, MemoryStatus.VALUE_ABSENT)
            && !entity.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING)
            && this.hasValidTarget(entity);
    }

    static enum Phase {
        MOVE_TO_TARGET,
        CATCHING,
        DONE;
    }
}
