package com.eightsidedsquare.angling.common.entity;

import com.eightsidedsquare.angling.common.entity.util.SunfishVariant;
import com.eightsidedsquare.angling.core.AnglingItems;
import com.eightsidedsquare.angling.core.AnglingSounds;
import com.eightsidedsquare.angling.core.AnglingUtil;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.util.GeckoLibUtil;
import java.util.Objects;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class SunfishEntity extends AbstractSchoolingFish implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private static final EntityDataAccessor<SunfishVariant> VARIANT = SynchedEntityData.defineId(SunfishEntity.class, SunfishVariant.TRACKED_DATA_HANDLER);

    public SunfishEntity(EntityType<? extends AbstractSchoolingFish> entityType, Level world) {
        super(entityType, world);
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, SunfishVariant.PUMPKINSEED);
    }

    protected SoundEvent getFlopSound() {
        return AnglingSounds.ENTITY_SUNFISH_FLOP;
    }

    public ItemStack getBucketItemStack() {
        return new ItemStack(AnglingItems.SUNFISH_BUCKET);
    }

    @Nullable
    protected SoundEvent getHurtSound(DamageSource source) {
        return AnglingSounds.ENTITY_SUNFISH_HURT;
    }

    @Nullable
    protected SoundEvent getDeathSound() {
        return AnglingSounds.ENTITY_SUNFISH_DEATH;
    }

    public SunfishVariant getVariant() {
        return (SunfishVariant)this.entityData.get(VARIANT);
    }

    public void saveToBucketTag(ItemStack stack) {
        super.saveToBucketTag(stack);
        CustomData.update(DataComponents.BUCKET_ENTITY_DATA, stack, nbt -> nbt.putString("BucketVariantTag", SunfishVariant.getId(this.getVariant()).toString()));
    }

    public void loadFromBucketTag(CompoundTag nbt) {
        super.loadFromBucketTag(nbt);
        nbt.getString("BucketVariantTag").ifPresent(variant -> this.setVariant(SunfishVariant.fromId(variant)));
    }

    public void tick() {
        super.tick();
        if (this.hasCustomName() && Objects.requireNonNull(this.getCustomName()).getString().equalsIgnoreCase("diansu")) {
            this.setVariant(SunfishVariant.DIANSUS_DIANSUR);
        }
    }

    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, EntitySpawnReason spawnReason, @Nullable SpawnGroupData entityData) {
        this.setVariant(AnglingUtil.getRandomTagValue(this.level(), SunfishVariant.Tag.NATURAL_SUNFISH, this.random));
        return super.finalizeSpawn(world, difficulty, spawnReason, entityData);
    }

    public void setVariant(SunfishVariant variant) {
        this.entityData.set(VARIANT, variant);
    }

    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putString("Variant", SunfishVariant.getId((SunfishVariant)this.entityData.get(VARIANT)).toString());
    }

    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.getString("Variant").ifPresent(variant -> this.setVariant(SunfishVariant.fromId(variant)));
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar animationData) {
        animationData.add(new AnimationController<>("controller", 2, this::controller));
    }

    private PlayState controller(AnimationTest<GeoAnimatable> event) {
        if (!this.isInWater()) {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.sunfish.flop"));
        } else {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.sunfish.idle"));
        }

        return PlayState.CONTINUE;
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
