package com.eightsidedsquare.angling.common.entity;

import com.eightsidedsquare.angling.common.entity.ai.PelicanBrain;
import com.eightsidedsquare.angling.common.entity.util.PelicanBeakEntityInitializer;
import com.eightsidedsquare.angling.core.AnglingCriteria;
import com.eightsidedsquare.angling.core.AnglingEntityDataSerializers;
import com.eightsidedsquare.angling.core.AnglingSounds;
import com.eightsidedsquare.angling.core.AnglingUtil;
import com.eightsidedsquare.angling.core.ai.AnglingMemoryModuleTypes;
import com.eightsidedsquare.angling.core.ai.AnglingSensorTypes;
import com.eightsidedsquare.angling.core.tags.AnglingEntityTypeTags;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.util.GeckoLibUtil;
import com.google.common.collect.ImmutableList;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class PelicanEntity extends Animal implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    protected static final ImmutableList<SensorType<? extends Sensor<? super PelicanEntity>>> SENSORS = ImmutableList.of(
        SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS, SensorType.HURT_BY, AnglingSensorTypes.PELICAN_ATTACKABLES
    );
    protected static final ImmutableList<MemoryModuleType<?>> MEMORY_MODULES = ImmutableList.of(
        MemoryModuleType.HAS_HUNTING_COOLDOWN,
        MemoryModuleType.IS_PANICKING,
        AnglingMemoryModuleTypes.SOARING_COOLDOWN,
        AnglingMemoryModuleTypes.CAN_TRADE,
        AnglingMemoryModuleTypes.HAS_TRADED
    );
    private static final Brain.Provider<PelicanEntity> BRAIN_PROVIDER = Brain.provider(MEMORY_MODULES, SENSORS, entity -> PelicanBrain.getActivities());
    protected static final EntityDataAccessor<Boolean> BEAK_OPEN = SynchedEntityData.defineId(PelicanEntity.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Boolean> DIVING = SynchedEntityData.defineId(PelicanEntity.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<CompoundTag> ENTITY_IN_BEAK = SynchedEntityData.defineId(PelicanEntity.class, AnglingEntityDataSerializers.COMPOUND_TAG);
    protected static final EntityDataAccessor<Integer> TIME_OFF_GROUND = SynchedEntityData.defineId(PelicanEntity.class, EntityDataSerializers.INT);

    @Nullable
    private CompoundTag displayedEntityNbt;
    @Nullable
    private Entity displayedEntity;

    public PelicanEntity(EntityType<? extends Animal> entityType, Level world) {
        super(entityType, world);
        this.moveControl = new FlyingMoveControl<>(this, 5, false);
    }

    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.isBeakOpen() && stack.getItem() instanceof MobBucketItem) {
            if (!(this.level() instanceof ServerLevel serverLevel)) {
                return InteractionResult.SUCCESS;
            }

            CompoundTag nbt = AnglingUtil.getBucketedEntityNbt(stack, serverLevel).orElse(null);
            if (nbt == null) {
                return InteractionResult.PASS;
            }

            serverLevel.playSound(null, this.blockPosition(), SoundEvents.BUCKET_EMPTY_FISH, SoundSource.NEUTRAL, 1.0F, 1.0F);
            if (!player.hasInfiniteMaterials()) {
                player.setItemInHand(hand, new ItemStack(Items.WATER_BUCKET));
            }

            this.getEntityInBeak()
                .ifPresent(
                    entity -> {
                        Vec3 vec3d = this.calculateViewVector(this.getXRot(), this.getYHeadRot())
                            .scale(0.5)
                            .add(this.getEyePosition())
                            .subtract(0.0, (double)entity.getBbHeight(), 0.0);
                        entity.setPos(vec3d.x, vec3d.y, vec3d.z);
                        entity.setYBodyRot(this.getYHeadRot());
                        entity.setYRot(this.getYHeadRot());
                        if (entity instanceof Bucketable bucketable) {
                            bucketable.setFromBucket(true);
                        }

                        serverLevel.addFreshEntity(entity);
                    }
                );
            this.setEntityInBeak(nbt);
            this.setBeakOpen(true);
            this.getBrain().setMemory(AnglingMemoryModuleTypes.HAS_TRADED, Unit.INSTANCE);
            this.getBrain().eraseMemory(AnglingMemoryModuleTypes.CAN_TRADE);
            if (player instanceof ServerPlayer serverPlayerEntity) {
                AnglingCriteria.TRADED_WITH_PELICAN.trigger(serverPlayerEntity);
            }

            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.PASS;
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
            .add(Attributes.MAX_HEALTH, 16.0)
            .add(Attributes.FLYING_SPEED, 0.1)
            .add(Attributes.MOVEMENT_SPEED, 0.1)
            .add(Attributes.ATTACK_DAMAGE, 1.0);
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BEAK_OPEN, false);
        builder.define(DIVING, false);
        builder.define(ENTITY_IN_BEAK, new CompoundTag());
        builder.define(TIME_OFF_GROUND, 0);
    }

    public int getTimeOffGround() {
        return this.entityData.get(TIME_OFF_GROUND);
    }

    public void setTimeOffGround(int timeOffGround) {
        this.entityData.set(TIME_OFF_GROUND, timeOffGround);
    }

    public boolean isBeakOpen() {
        return this.entityData.get(BEAK_OPEN);
    }

    public void setBeakOpen(boolean open) {
        this.entityData.set(BEAK_OPEN, open);
    }

    public boolean isDiving() {
        return this.entityData.get(DIVING);
    }

    public void setDiving(boolean diving) {
        this.entityData.set(DIVING, diving);
    }

    public Optional<Entity> getEntityInBeak() {
        return AnglingUtil.entityFromNbt(this.getEntityInBeakNbt(), this.level());
    }

    /** The entity in the beak, which is only recreated when it changes. */
    @Nullable
    public Entity getDisplayedEntityInBeak() {
        CompoundTag nbt = this.getEntityInBeakNbt();
        if (nbt != this.displayedEntityNbt) {
            this.displayedEntityNbt = nbt;
            this.displayedEntity = this.getEntityInBeak().orElse(null);
            if (this.displayedEntity != null) {
                // Renderers need an id, which is only assigned to entities that are in a world
                this.displayedEntity.setId(this.getId());
            }
        }

        return this.displayedEntity;
    }

    protected EntityDimensions getDefaultDimensions(Pose pose) {
        EntityDimensions entityDimensions = super.getDefaultDimensions(pose);
        return !this.isFlying() && !this.isInWater() ? entityDimensions : EntityDimensions.fixed(entityDimensions.width(), 0.75F).withEyeHeight(0.95F * 0.75F);
    }

    public CompoundTag getEntityInBeakNbt() {
        return (CompoundTag)this.entityData.get(ENTITY_IN_BEAK);
    }

    public void setEntityInBeak(CompoundTag nbt) {
        this.entityData.set(ENTITY_IN_BEAK, nbt);
    }

    public void setEntityInBeak(Entity entity) {
        this.setEntityInBeak(AnglingUtil.entityToNbt(entity, true));
    }

    public boolean hasEntityInBeak() {
        return this.getEntityInBeakNbt().getString("id").isPresent();
    }

    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("BeakOpen", this.isBeakOpen());
        output.putBoolean("Diving", this.isDiving());
        output.putInt("TimeOffGround", this.getTimeOffGround());
        if (this.getEntityInBeakNbt() != null) {
            output.store("EntityInBeak", CompoundTag.CODEC, this.getEntityInBeakNbt());
        }
    }

    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setBeakOpen(input.getBooleanOr("BeakOpen", false));
        this.setDiving(input.getBooleanOr("Diving", false));
        this.setTimeOffGround(input.getIntOr("TimeOffGround", 0));
        input.read("EntityInBeak", CompoundTag.CODEC).ifPresent(this::setEntityInBeak);
    }

    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, EntitySpawnReason spawnReason, @Nullable SpawnGroupData entityData) {
        this.getBrain().setMemoryWithExpiry(AnglingMemoryModuleTypes.SOARING_COOLDOWN, Unit.INSTANCE, 100L);
        this.setEntityInBeak(this.initializeEntityInBeak());
        this.setBeakOpen(true);
        return super.finalizeSpawn(world, difficulty, spawnReason, entityData);
    }

    private CompoundTag initializeEntityInBeak() {
        CompoundTag nbt = new CompoundTag();
        TagKey<EntityType<?>> tag = this.random.nextInt(5) == 0
            ? AnglingEntityTypeTags.UNCOMMON_ENTITIES_IN_PELICAN_BEAK
            : AnglingEntityTypeTags.COMMON_ENTITIES_IN_PELICAN_BEAK;
        EntityType<?> type = AnglingUtil.getRandomTagValue(this.level(), tag, this.random);
        nbt.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
        nbt.putBoolean("FromBucket", true);
        if (type.builtInRegistryHolder().is(AnglingEntityTypeTags.HUNTED_BY_PELICAN_WHEN_BABY)) {
            nbt.putInt("Age", -24000);
        }

        return PelicanBeakEntityInitializer.getInitializer(type).initialize(nbt, this.random, this.level());
    }

    protected boolean isFlapping() {
        return !this.onGround();
    }

    public boolean hurtServer(ServerLevel world, DamageSource source, float amount) {
        boolean bl = super.hurtServer(world, source, amount);
        if (bl) {
            this.setBeakOpen(false);
        }

        return bl;
    }

    public boolean causeFallDamage(double fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    protected PathNavigation createNavigation(Level world) {
        FlyingPathNavigation birdNavigation = new FlyingPathNavigation(this, world);
        birdNavigation.setCanOpenDoors(false);
        birdNavigation.setCanFloat(true);
        return birdNavigation;
    }

    @Nullable
    protected SoundEvent getAmbientSound() {
        return this.getBrain().checkMemory(AnglingMemoryModuleTypes.CAN_TRADE, MemoryStatus.VALUE_PRESENT)
                && this.getBrain().getActiveNonCoreActivity().orElse(Activity.CORE).equals(Activity.IDLE)
                && this.getBrain().checkMemory(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT)
            ? AnglingSounds.ENTITY_PELICAN_AMBIENT
            : null;
    }

    @Nullable
    protected SoundEvent getHurtSound(DamageSource source) {
        return AnglingSounds.ENTITY_PELICAN_HURT;
    }

    @Nullable
    protected SoundEvent getDeathSound() {
        return AnglingSounds.ENTITY_PELICAN_DEATH;
    }

    public void aiStep() {
        super.aiStep();
        this.setTimeOffGround(this.onGround() ? 0 : this.getTimeOffGround() + 1);
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (TIME_OFF_GROUND.equals(data)) {
            this.refreshDimensions();
        }
    }

    public void travel(Vec3 movementInput) {
        if (this.isInWater()) {
            this.moveRelative(this.getSpeed() * 0.75F, movementInput);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8F));
        } else if (this.isInLava()) {
            this.moveRelative(0.02F, movementInput);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
        } else {
            this.moveRelative(this.getSpeed(), movementInput);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.91F));
        }
    }

    @Nullable
    public AgeableMob getBreedOffspring(ServerLevel world, AgeableMob entity) {
        return null;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar animationData) {
        animationData.add(new AnimationController<>("controller", 4, this::controller));
        animationData.add(new AnimationController<>("beak_controller", 2, this::beakController));
    }

    public boolean isFlying() {
        return this.getTimeOffGround() > 5;
    }

    private PlayState controller(AnimationTest<GeoAnimatable> event) {
        PelicanEntity entity = (PelicanEntity)event.animatable();
        if (entity.isDiving() && entity.isFlying()) {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.pelican.diving"));
        } else if (entity.isInWater()) {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.pelican.swimming"));
        } else if (entity.isFlying()) {
            if (Math.abs(entity.getDeltaMovement().y) > 0.05) {
                event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.pelican.flying"));
            } else {
                event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.pelican.flapping"));
            }
        } else if (event.isMoving()) {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.pelican.walking"));
        } else {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.pelican.idle"));
        }

        return PlayState.CONTINUE;
    }

    private PlayState beakController(AnimationTest<GeoAnimatable> event) {
        PelicanEntity entity = (PelicanEntity)event.animatable();
        if (entity.isBeakOpen()) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.pelican.beak_opened"));
        } else {
            return PlayState.STOP;
        }
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    protected Brain<PelicanEntity> makeBrain(Brain.Packed packedBrain) {
        return BRAIN_PROVIDER.makeBrain(this, packedBrain);
    }

    public boolean removeWhenFarAway(double distanceSquared) {
        return !this.hasCustomName() && !this.isPersistenceRequired();
    }

    public Brain<PelicanEntity> getBrain() {
        return (Brain<PelicanEntity>)super.getBrain();
    }

    protected void customServerAiStep(ServerLevel level) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("pelicanBrain");
        this.getBrain().tick(level, this);
        profiler.pop();
        profiler.push("pelicanActivityUpdate");
        PelicanBrain.updateActivities(this);
        profiler.pop();
        super.customServerAiStep(level);
    }

    public boolean isFood(ItemStack stack) {
        return false;
    }
}
