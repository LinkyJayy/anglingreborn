package com.eightsidedsquare.angling.common.entity.ai;

import com.eightsidedsquare.angling.common.entity.PelicanEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.NearestVisibleLivingEntitySensor;

public class PelicanAttackablesSensor extends NearestVisibleLivingEntitySensor {
    protected boolean isMatchingEntity(ServerLevel level, LivingEntity entity, LivingEntity target) {
        if (entity instanceof PelicanEntity pelicanEntity
            && !pelicanEntity.hasEntityInBeak()
            && (!(target instanceof Mob mob) || !mob.isPersistenceRequired() && !mob.hasCustomName())
            && (!(target instanceof Bucketable bucketable) || !bucketable.fromBucket())
            && target.distanceTo(entity) < 40.0F
            && PelicanBrain.canPutInBeak(target)
            && !entity.getBrain().hasMemoryValue(MemoryModuleType.HAS_HUNTING_COOLDOWN)) {
            return true;
        }

        return false;
    }

    protected MemoryModuleType<LivingEntity> getMemoryToSet() {
        return MemoryModuleType.NEAREST_ATTACKABLE;
    }
}
