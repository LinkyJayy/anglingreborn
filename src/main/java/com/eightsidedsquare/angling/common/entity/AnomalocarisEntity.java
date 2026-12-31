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
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

public class AnomalocarisEntity extends AbstractFish implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public AnomalocarisEntity(EntityType<? extends AbstractFish> entityType, Level world) {
        super(entityType, world);
    }

    protected SoundEvent getFlopSound() {
        return AnglingSounds.ENTITY_ANOMALOCARIS_FLOP;
    }

    public ItemStack getBucketItemStack() {
        return new ItemStack(AnglingItems.ANOMALOCARIS_BUCKET);
    }

    @Nullable
    protected SoundEvent getHurtSound(DamageSource source) {
        return AnglingSounds.ENTITY_ANOMALOCARIS_HURT;
    }

    @Nullable
    protected SoundEvent getDeathSound() {
        return AnglingSounds.ENTITY_ANOMALOCARIS_DEATH;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar animationData) {
        animationData.add(new AnimationController<>("controller", 2, this::controller));
    }

    private PlayState controller(AnimationTest<GeoAnimatable> event) {
        return event.setAndContinue(RawAnimation.begin().thenLoop("animation.anomalocaris.idle"));
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    public static boolean canSpawn(EntityType<AnomalocarisEntity> type, ServerLevelAccessor world, EntitySpawnReason spawnReason, BlockPos pos, RandomSource random) {
        return pos.getY() <= world.getSeaLevel() - 33 && world.getBlockState(pos).is(Blocks.WATER);
    }
}
