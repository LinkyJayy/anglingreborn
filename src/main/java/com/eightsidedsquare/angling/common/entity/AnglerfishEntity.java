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
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public class AnglerfishEntity extends AbstractFish implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public AnglerfishEntity(EntityType<? extends AbstractFish> entityType, Level world) {
        super(entityType, world);
    }

    protected SoundEvent getFlopSound() {
        return AnglingSounds.ENTITY_ANGLERFISH_FLOP;
    }

    @Nullable
    protected SoundEvent getHurtSound(DamageSource source) {
        return AnglingSounds.ENTITY_ANGLERFISH_HURT;
    }

    @Nullable
    protected SoundEvent getDeathSound() {
        return AnglingSounds.ENTITY_ANGLERFISH_DEATH;
    }

    public ItemStack getBucketItemStack() {
        return new ItemStack(AnglingItems.ANGLERFISH_BUCKET);
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar animationData) {
        animationData.add(new AnimationController<>("controller", 2, this::controller));
    }

    private PlayState controller(AnimationTest<GeoAnimatable> event) {
        if (!this.isInWater()) {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.anglerfish.flop"));
        } else {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.anglerfish.idle"));
        }

        return PlayState.CONTINUE;
    }
}
