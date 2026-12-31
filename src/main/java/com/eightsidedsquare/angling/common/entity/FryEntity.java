package com.eightsidedsquare.angling.common.entity;

import com.eightsidedsquare.angling.common.entity.util.FishSpawningComponent;
import com.eightsidedsquare.angling.core.AnglingEntityDataSerializers;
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
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class FryEntity extends AbstractFish implements GeoEntity {
    private static final int DEFAULT_COLOR = 16777215;
    private static final int DEFAULT_AGE = -12000;
    private static final String DEFAULT_GROW_UP_TO = "minecraft:cod";
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(FryEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(FryEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<CompoundTag> VARIANT = SynchedEntityData.defineId(FryEntity.class, AnglingEntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<String> GROW_UP_TO = SynchedEntityData.defineId(FryEntity.class, EntityDataSerializers.STRING);

    public FryEntity(EntityType<? extends AbstractFish> entityType, Level world) {
        super(entityType, world);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.5).add(Attributes.MAX_HEALTH, 2.0);
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(COLOR, DEFAULT_COLOR);
        builder.define(AGE, DEFAULT_AGE);
        builder.define(VARIANT, new CompoundTag());
        builder.define(GROW_UP_TO, DEFAULT_GROW_UP_TO);
    }

    public void growUp() {
        if (this.level() instanceof ServerLevel serverLevel && FishSpawningComponent.get(this).canGrowUp()) {
            this.getGrowUpEntity().ifPresent(entityType -> {
                Entity adult = entityType.create(serverLevel, EntitySpawnReason.CONVERSION);
                if (adult != null) {
                    CompoundTag nbt = AnglingUtil.entityToNbt(adult, false);
                    nbt.merge(this.getVariant());
                    AnglingUtil.loadEntityData(adult, nbt);
                    adult.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
                    if (adult instanceof Mob mob) {
                        mob.setPersistenceRequired();
                    }

                    serverLevel.addFreshEntity(adult);
                    this.discard();
                }
            });
        }
    }

    public void saveToBucketTag(ItemStack stack) {
        super.saveToBucketTag(stack);
        CustomData.update(DataComponents.BUCKET_ENTITY_DATA, stack, nbt -> {
            nbt.putInt("Color", this.getColor());
            nbt.putInt("Age", this.getAge());
            nbt.put("Variant", this.getVariant());
            nbt.putString("GrowUpTo", this.getGrowUpTo());
        });
    }

    public void loadFromBucketTag(CompoundTag nbt) {
        super.loadFromBucketTag(nbt);
        nbt.getInt("Color").ifPresent(this::setColor);
        nbt.getInt("Age").ifPresent(this::setAge);
        nbt.getCompound("Variant").ifPresent(this::setVariant);
        nbt.getString("GrowUpTo").ifPresent(this::setGrowUpTo);
    }

    public void baseTick() {
        super.baseTick();
        if (this.getAge() < 0) {
            this.setAge(this.getAge() + 1);
        }

        if (this.getAge() >= 0) {
            this.growUp();
        }
    }

    public Optional<EntityType<?>> getGrowUpEntity() {
        return Optional.ofNullable(Identifier.tryParse(this.getGrowUpTo())).flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional);
    }

    public String getGrowUpTo() {
        return this.entityData.get(GROW_UP_TO);
    }

    public void setGrowUpTo(String type) {
        this.entityData.set(GROW_UP_TO, type);
    }

    public int getColor() {
        return this.entityData.get(COLOR);
    }

    public void setColor(int color) {
        this.entityData.set(COLOR, color);
    }

    public int getAge() {
        return this.entityData.get(AGE);
    }

    public void setAge(int age) {
        this.entityData.set(AGE, age);
    }

    public CompoundTag getVariant() {
        return (CompoundTag)this.entityData.get(VARIANT);
    }

    public void setVariant(CompoundTag variant) {
        this.entityData.set(VARIANT, variant);
    }

    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setColor(input.getIntOr("Color", DEFAULT_COLOR));
        this.setAge(input.getIntOr("Age", DEFAULT_AGE));
        input.read("Variant", CompoundTag.CODEC).ifPresent(this::setVariant);

        this.setGrowUpTo(input.getStringOr("GrowUpTo", DEFAULT_GROW_UP_TO));
    }

    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Color", this.getColor());
        output.putInt("Age", this.getAge());
        output.store("Variant", CompoundTag.CODEC, this.getVariant());
        output.putString("GrowUpTo", this.getGrowUpTo());
    }

    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        FishSpawningComponent component = FishSpawningComponent.get(this);
        if (stack.is(Items.FERMENTED_SPIDER_EYE) && component.canGrowUp()) {
            stack.consume(1, player);

            component.setCanGrowUp(false);
            return InteractionResult.SUCCESS;
        } else if (stack.is(AnglingItems.WORM) && component.canGrowUp()) {
            stack.consume(1, player);

            component.createGrowUpParticles();
            this.setAge(this.getAge() + (int)((float)(this.getAge() * -1) * 0.05F));
            return InteractionResult.SUCCESS;
        } else {
            return super.mobInteract(player, hand);
        }
    }

    protected SoundEvent getFlopSound() {
        return AnglingSounds.ENTITY_FRY_FLOP;
    }

    @Nullable
    protected SoundEvent getHurtSound(DamageSource source) {
        return AnglingSounds.ENTITY_FRY_HURT;
    }

    @Nullable
    protected SoundEvent getDeathSound() {
        return AnglingSounds.ENTITY_FRY_DEATH;
    }

    public boolean shouldDropExperience() {
        return false;
    }

    public ItemStack getBucketItemStack() {
        return new ItemStack(AnglingItems.FRY_BUCKET);
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar animationData) {
        animationData.add(new AnimationController<>("controller", 2, this::controller));
    }

    private PlayState controller(AnimationTest<GeoAnimatable> event) {
        if (!this.isInWater()) {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.fry.flop"));
        } else {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.fry.idle"));
        }

        return PlayState.CONTINUE;
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
