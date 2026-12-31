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
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class SeahorseEntity extends AbstractFish implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public SeahorseEntity(EntityType<? extends AbstractFish> entityType, Level world) {
        super(entityType, world);
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new SeahorseEntity.MoveToKelpGoal(this));
    }

    protected SoundEvent getFlopSound() {
        return AnglingSounds.ENTITY_SEAHORSE_FLOP;
    }

    @Nullable
    protected SoundEvent getHurtSound(DamageSource source) {
        return AnglingSounds.ENTITY_SEAHORSE_HURT;
    }

    @Nullable
    protected SoundEvent getDeathSound() {
        return AnglingSounds.ENTITY_SEAHORSE_DEATH;
    }

    public ItemStack getBucketItemStack() {
        return new ItemStack(AnglingItems.SEAHORSE_BUCKET);
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar animationData) {
        animationData.add(new AnimationController<>("controller", 2, this::controller));
    }

    private PlayState controller(AnimationTest<GeoAnimatable> event) {
        if (!this.isInWater()) {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.seahorse.flop"));
        } else {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.seahorse.idle"));
        }

        return PlayState.CONTINUE;
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    static class MoveToKelpGoal extends MoveToBlockGoal {
        public MoveToKelpGoal(SeahorseEntity mob) {
            super(mob, 1.0, 6, 6);
        }

        public double acceptedDistance() {
            return 0.0;
        }

        protected boolean isValidTarget(LevelReader world, BlockPos pos) {
            BlockState state = world.getBlockState(pos.above());
            return state.is(Blocks.KELP) || state.is(Blocks.KELP_PLANT);
        }
    }
}
