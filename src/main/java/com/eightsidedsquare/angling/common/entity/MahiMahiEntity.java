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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public class MahiMahiEntity extends AbstractFish implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public MahiMahiEntity(EntityType<? extends AbstractFish> entityType, Level world) {
        super(entityType, world);
    }

    protected SoundEvent getFlopSound() {
        return AnglingSounds.ENTITY_MAHI_MAHI_FLOP;
    }

    @Nullable
    protected SoundEvent getHurtSound(DamageSource source) {
        return AnglingSounds.ENTITY_MAHI_MAHI_HURT;
    }

    @Nullable
    protected SoundEvent getDeathSound() {
        return AnglingSounds.ENTITY_MAHI_MAHI_DEATH;
    }

    public ItemStack getBucketItemStack() {
        return new ItemStack(AnglingItems.MAHI_MAHI_BUCKET);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0);
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar animationData) {
        animationData.add(new AnimationController<>("controller", 2, this::controller));
    }

    private PlayState controller(AnimationTest<GeoAnimatable> event) {
        if (!this.isInWater()) {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.mahi_mahi.flop"));
        } else {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.mahi_mahi.idle"));
        }

        return PlayState.CONTINUE;
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
