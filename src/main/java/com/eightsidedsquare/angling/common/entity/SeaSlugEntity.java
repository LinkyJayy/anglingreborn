package com.eightsidedsquare.angling.common.entity;

import com.eightsidedsquare.angling.common.entity.ai.EatAlgaeGoal;
import com.eightsidedsquare.angling.common.entity.ai.GoToWaterGoal;
import com.eightsidedsquare.angling.common.entity.ai.SeaSlugLayEggsGoal;
import com.eightsidedsquare.angling.common.entity.ai.SeaSlugMateGoal;
import com.eightsidedsquare.angling.common.entity.ai.WanderAroundWaterGoal;
import com.eightsidedsquare.angling.common.entity.util.SeaSlugColor;
import com.eightsidedsquare.angling.common.entity.util.SeaSlugPattern;
import com.eightsidedsquare.angling.core.AnglingBlocks;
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
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class SeaSlugEntity extends WaterAnimal implements GeoEntity, Bucketable {
    private static final EntityDataAccessor<SeaSlugPattern> PATTERN = SynchedEntityData.defineId(SeaSlugEntity.class, SeaSlugPattern.TRACKED_DATA_HANDLER);
    private static final EntityDataAccessor<SeaSlugColor> BASE_COLOR = SynchedEntityData.defineId(SeaSlugEntity.class, SeaSlugColor.TRACKED_DATA_HANDLER);
    private static final EntityDataAccessor<SeaSlugColor> PATTERN_COLOR = SynchedEntityData.defineId(SeaSlugEntity.class, SeaSlugColor.TRACKED_DATA_HANDLER);
    private static final EntityDataAccessor<Boolean> BIOLUMINESCENT = SynchedEntityData.defineId(SeaSlugEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FROM_BUCKET = SynchedEntityData.defineId(SeaSlugEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HAS_EGGS = SynchedEntityData.defineId(SeaSlugEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<CompoundTag> MATE_DATA = SynchedEntityData.defineId(SeaSlugEntity.class, AnglingEntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Integer> LOVE_TICKS = SynchedEntityData.defineId(SeaSlugEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LOVE_COOLDOWN = SynchedEntityData.defineId(SeaSlugEntity.class, EntityDataSerializers.INT);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public SeaSlugEntity(EntityType<? extends WaterAnimal> entityType, Level world) {
        super(entityType, world);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.getNavigation().setCanFloat(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 3.0).add(Attributes.MOVEMENT_SPEED, 0.05);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new GoToWaterGoal(this, 2.0, 6));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.25));
        this.goalSelector.addGoal(2, new SeaSlugMateGoal(this));
        this.goalSelector.addGoal(3, new SeaSlugLayEggsGoal(this));
        this.goalSelector.addGoal(4, new WanderAroundWaterGoal(this, 1.0));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(7, new EatAlgaeGoal(this, 1.25, 12));
    }

    protected void travelInWater(Vec3 movementInput, double baseGravity, boolean isFalling, double oldY) {
        this.moveRelative(0.01F, movementInput.scale(50.0));
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
        if (this.getTarget() == null) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.005, 0.0));
        }
    }

    @Nullable
    protected SoundEvent getHurtSound(DamageSource source) {
        return AnglingSounds.ENTITY_SEA_SLUG_HURT;
    }

    @Nullable
    protected SoundEvent getDeathSound() {
        return AnglingSounds.ENTITY_SEA_SLUG_DEATH;
    }

    @Nullable
    public SpawnGroupData finalizeSpawn(
        ServerLevelAccessor world, DifficultyInstance difficulty, EntitySpawnReason spawnReason, @Nullable SpawnGroupData entityData
    ) {
        this.setPattern(AnglingUtil.getRandomTagValue(this.level(), SeaSlugPattern.Tag.NATURAL_PATTERNS, this.random));
        this.setBaseColor(AnglingUtil.getRandomTagValue(this.level(), SeaSlugColor.Tag.BASE_COLORS, this.random));
        this.setPatternColor(AnglingUtil.getRandomTagValue(this.level(), SeaSlugColor.Tag.PATTERN_COLORS, this.random));
        this.setBioluminescent(this.random.nextBoolean());
        return super.finalizeSpawn(world, difficulty, spawnReason, entityData);
    }

    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || this.fromBucket();
    }

    public boolean removeWhenFarAway(double distanceSquared) {
        return !this.fromBucket() && !this.hasCustomName();
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PATTERN, SeaSlugPattern.NONE);
        builder.define(BASE_COLOR, SeaSlugColor.IVORY);
        builder.define(PATTERN_COLOR, SeaSlugColor.IVORY);
        builder.define(BIOLUMINESCENT, true);
        builder.define(FROM_BUCKET, false);
        builder.define(HAS_EGGS, false);
        builder.define(MATE_DATA, new CompoundTag());
        builder.define(LOVE_TICKS, 0);
        builder.define(LOVE_COOLDOWN, 0);
    }

    public void setBaseColor(SeaSlugColor color) {
        this.entityData.set(BASE_COLOR, color);
    }

    public SeaSlugColor getBaseColor() {
        return (SeaSlugColor)this.entityData.get(BASE_COLOR);
    }

    public void setPatternColor(SeaSlugColor color) {
        this.entityData.set(PATTERN_COLOR, color);
    }

    public SeaSlugColor getPatternColor() {
        return (SeaSlugColor)this.entityData.get(PATTERN_COLOR);
    }

    public void setPattern(SeaSlugPattern pattern) {
        this.entityData.set(PATTERN, pattern);
    }

    public SeaSlugPattern getPattern() {
        return (SeaSlugPattern)this.entityData.get(PATTERN);
    }

    public void setBioluminescent(boolean bioluminescent) {
        this.entityData.set(BIOLUMINESCENT, bioluminescent);
    }

    public boolean isBioluminescent() {
        return this.entityData.get(BIOLUMINESCENT);
    }

    public void setHasEggs(boolean hasEggs) {
        this.entityData.set(HAS_EGGS, hasEggs);
    }

    public boolean hasEggs() {
        return this.entityData.get(HAS_EGGS);
    }

    public void setMateData(CompoundTag mateData) {
        this.entityData.set(MATE_DATA, mateData);
    }

    public CompoundTag getMateData() {
        return (CompoundTag)this.entityData.get(MATE_DATA);
    }

    public void setLoveTicks(int ticks) {
        this.entityData.set(LOVE_TICKS, ticks);
    }

    public int getLoveTicks() {
        return this.entityData.get(LOVE_TICKS);
    }

    public void setLoveCooldown(int cooldown) {
        this.entityData.set(LOVE_COOLDOWN, cooldown);
    }

    public int getLoveCooldown() {
        return this.entityData.get(LOVE_COOLDOWN);
    }

    public boolean isInLove() {
        return this.getLoveTicks() > 0;
    }

    public boolean hasLoveCooldown() {
        return this.getLoveCooldown() > 0;
    }

    public CompoundTag writeMateData(CompoundTag nbt) {
        nbt.putString("Pattern", this.getPattern().getId().toString());
        nbt.putString("BaseColor", this.getBaseColor().getId().toString());
        nbt.putString("PatternColor", this.getPatternColor().getId().toString());
        nbt.putBoolean("Bioluminescent", this.isBioluminescent());
        return nbt;
    }

    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putString("Pattern", this.getPattern().getId().toString());
        output.putString("BaseColor", this.getBaseColor().getId().toString());
        output.putString("PatternColor", this.getPatternColor().getId().toString());
        output.putBoolean("Bioluminescent", this.isBioluminescent());
        output.putBoolean("FromBucket", this.fromBucket());
        output.putBoolean("HasEggs", this.hasEggs());
        output.store("MateData", CompoundTag.CODEC, this.getMateData());
        output.putInt("LoveTicks", this.getLoveTicks());
        output.putInt("LoveCooldown", this.getLoveCooldown());
    }

    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setPattern(SeaSlugPattern.fromId(input.getStringOr("Pattern", "")));
        this.setBaseColor(SeaSlugColor.fromId(input.getStringOr("BaseColor", "")));
        this.setPatternColor(SeaSlugColor.fromId(input.getStringOr("PatternColor", "")));
        this.setBioluminescent(input.getBooleanOr("Bioluminescent", false));
        this.setFromBucket(input.getBooleanOr("FromBucket", false));
        this.setHasEggs(input.getBooleanOr("HasEggs", false));
        this.setLoveTicks(input.getIntOr("LoveTicks", 0));
        this.setLoveCooldown(input.getIntOr("LoveCooldown", 0));
        input.read("MateData", CompoundTag.CODEC).ifPresent(this::setMateData);
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar animationData) {
        animationData.add(new AnimationController<>("ambient_controller", 0, this::ambientController));
        animationData.add(new AnimationController<>("controller", 0, this::controller));
    }

    private PlayState ambientController(AnimationTest<GeoAnimatable> event) {
        return event.setAndContinue(RawAnimation.begin().thenLoop("animation.sea_slug.ambient"));
    }

    private PlayState controller(AnimationTest<GeoAnimatable> event) {
        if (new Vec3(this.getDeltaMovement().x(), 0.0, this.getDeltaMovement().z()).length() > 0.005) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.sea_slug.moving"));
        } else {
            return PlayState.STOP;
        }
    }

    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(AnglingBlocks.ALGAE.asItem()) && !this.isInLove() && !this.hasLoveCooldown() && !this.hasEggs()) {
            this.setLoveTicks(600);
            this.createHeartParticles();
            stack.consume(1, player);

            return InteractionResult.SUCCESS;
        } else {
            return Bucketable.bucketMobPickup(player, hand, this).orElseGet(() -> super.mobInteract(player, hand));
        }
    }

    public void createHeartParticles() {
        if (!this.level().isClientSide()) {
            ((ServerLevel)this.level())
                .sendParticles(ParticleTypes.HEART, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), 7, 0.25, 0.25, 0.25, 0.0);
        }
    }

    protected void customServerAiStep(ServerLevel level) {
        if (this.hasLoveCooldown()) {
            this.setLoveCooldown(this.getLoveCooldown() - 1);
        }

        if (this.isInLove()) {
            this.setLoveTicks(this.getLoveTicks() - 1);
        }

        super.customServerAiStep(level);
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    public boolean fromBucket() {
        return this.entityData.get(FROM_BUCKET);
    }

    public void setFromBucket(boolean fromBucket) {
        this.entityData.set(FROM_BUCKET, fromBucket);
    }

    public void saveToBucketTag(ItemStack stack) {
        Bucketable.saveDefaultDataToBucketTag(this, stack);
        CustomData.update(DataComponents.BUCKET_ENTITY_DATA, stack, nbt -> {
            this.writeMateData(nbt);
            nbt.putBoolean("HasEggs", this.hasEggs());
            nbt.put("MateData", this.getMateData());
            nbt.putInt("LoveTicks", this.getLoveTicks());
            nbt.putInt("LoveCooldown", this.getLoveCooldown());
        });
    }

    public void loadFromBucketTag(CompoundTag nbt) {
        Bucketable.loadDefaultDataFromBucketTag(this, nbt);
        nbt.getString("Pattern").ifPresent(pattern -> this.setPattern(SeaSlugPattern.fromId(pattern)));
        nbt.getString("BaseColor").ifPresent(color -> this.setBaseColor(SeaSlugColor.fromId(color)));
        nbt.getString("PatternColor").ifPresent(color -> this.setPatternColor(SeaSlugColor.fromId(color)));
        nbt.getBoolean("Bioluminescent").ifPresent(this::setBioluminescent);
        nbt.getBoolean("HasEggs").ifPresent(this::setHasEggs);
        nbt.getCompound("MateData").ifPresent(this::setMateData);
        nbt.getInt("LoveTicks").ifPresent(this::setLoveTicks);
        nbt.getInt("LoveCooldown").ifPresent(this::setLoveCooldown);
    }

    public ItemStack getBucketItemStack() {
        return new ItemStack(AnglingItems.SEA_SLUG_BUCKET);
    }

    public SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_FISH;
    }
}
