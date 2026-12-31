package com.eightsidedsquare.angling.common.entity;

import com.eightsidedsquare.angling.core.AnglingItems;
import com.eightsidedsquare.angling.core.AnglingSounds;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.util.GeckoLibUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

public class NautilusEntity extends AbstractFish implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public NautilusEntity(EntityType<? extends AbstractFish> entityType, Level world) {
        super(entityType, world);
    }

    protected SoundEvent getFlopSound() {
        return SoundEvents.COD_FLOP;
    }

    @Nullable
    protected SoundEvent getHurtSound(DamageSource source) {
        return AnglingSounds.ENTITY_NAUTILUS_HURT;
    }

    @Nullable
    protected SoundEvent getDeathSound() {
        return AnglingSounds.ENTITY_NAUTILUS_DEATH;
    }

    public ItemStack getBucketItemStack() {
        return new ItemStack(AnglingItems.NAUTILUS_BUCKET);
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar animationData) {
        animationData.add(new AnimationController<>("controller", 2, this::controller));
    }

    public void aiStep() {
        if (!this.isInWater() && this.onGround() && this.verticalCollision) {
            this.verticalCollision = false;
        } else if (this.isAlive() && this.isInWater() && this.level().isClientSide() && this.getDeltaMovement().length() > 0.025F) {
            this.level().addParticle(ParticleTypes.BUBBLE, this.getX(), this.getEyeY(), this.getZ(), 0.0, 0.0, 0.0);
        }

        super.aiStep();
    }

    private PlayState controller(AnimationTest<GeoAnimatable> event) {
        if (event.isMoving() && this.isInWater()) {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.nautilus.moving"));
        } else {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.nautilus.idle"));
        }

        return PlayState.CONTINUE;
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    public static boolean canSpawn(EntityType<? extends WaterAnimal> type, LevelAccessor world, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        int seaLevel = world.getSeaLevel();
        return pos.getY() >= seaLevel - 40
            && pos.getY() <= seaLevel - 16
            && world.getFluidState(pos.below()).is(FluidTags.WATER)
            && world.getBlockState(pos.above()).is(Blocks.WATER);
    }
}
