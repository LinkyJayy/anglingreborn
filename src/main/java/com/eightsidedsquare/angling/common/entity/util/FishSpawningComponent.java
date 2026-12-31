package com.eightsidedsquare.angling.common.entity.util;

import com.eightsidedsquare.angling.core.AnglingBlocks;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** The breeding state attached to every fish. */
public class FishSpawningComponent {
    public static final String KEY = "angling:fish_spawning";
    private final AbstractFish entity;
    private int loveTicks;
    private int loveCooldown;
    @Nullable
    private CompoundTag mateData;
    private boolean carryingRoe;
    private boolean canGrowUp = true;
    private boolean wasFed;

    public FishSpawningComponent(AbstractFish entity) {
        this.entity = entity;
    }

    public static FishSpawningComponent get(AbstractFish entity) {
        return ((FishSpawningHolder)entity).angling$getFishSpawning();
    }

    @Nullable
    public CompoundTag getMateData() {
        return this.mateData;
    }

    public void setMateData(@Nullable CompoundTag mateData) {
        this.mateData = mateData;
    }

    public boolean isCarryingRoe() {
        return this.carryingRoe;
    }

    public boolean isInLove() {
        return this.loveTicks > 0;
    }

    public void setWasFed(boolean wasFed) {
        this.wasFed = wasFed;
    }

    public boolean wasFed() {
        return this.wasFed;
    }

    public void tick() {
        if (this.loveCooldown > 0) {
            this.loveCooldown--;
        }

        if (this.loveTicks > 0) {
            this.loveTicks--;
        }

        if (this.wasFed() && !this.entity.level().isClientSide() && this.entity.getRandom().nextIntBetweenInclusive(0, 400) == 0) {
            BlockState state = this.entity.getInBlockState();
            if (state.is(Blocks.WATER) && state.getFluidState().is(Fluids.WATER)) {
                Direction.allShuffled(this.entity.getRandom()).stream().filter(this::canPlaceAlgaeAt).findFirst().ifPresent(d -> {
                    this.entity.level().setBlock(
                        this.entity.blockPosition(),
                        AnglingBlocks.ALGAE.defaultBlockState()
                            .setValue(MultifaceBlock.getFaceProperty(d), true)
                            .setValue(BlockStateProperties.WATERLOGGED, true),
                        3
                    );
                    this.setWasFed(false);
                });
            }
        }
    }

    private boolean canPlaceAlgaeAt(Direction d) {
        return MultifaceBlock.canAttachTo(this.entity.level(), this.entity.blockPosition(), d);
    }

    public boolean canGrowUp() {
        return this.canGrowUp;
    }

    public void setCanGrowUp(boolean canGrowUp) {
        this.canGrowUp = canGrowUp;
    }

    public boolean hasCooldown() {
        return this.loveCooldown > 0;
    }

    public void setCarryingRoe(boolean carryingRoe) {
        this.carryingRoe = carryingRoe;
    }

    public void setLoveTicks(int ticks) {
        this.loveTicks = ticks;
    }

    public void setLoveCooldown(int ticks) {
        this.loveCooldown = ticks;
    }

    public void createHeartParticles() {
        if (this.entity.level() instanceof ServerLevel world) {
            world.sendParticles(
                ParticleTypes.HEART, this.entity.getRandomX(1.0), this.entity.getRandomY() + 0.5, this.entity.getRandomZ(1.0), 7, 0.25, 0.25, 0.25, 0.0
            );
        }
    }

    public void createGrowUpParticles() {
        if (this.entity.level() instanceof ServerLevel world) {
            world.sendParticles(
                ParticleTypes.HAPPY_VILLAGER, this.entity.getRandomX(1.0), this.entity.getRandomY() + 0.25, this.entity.getRandomZ(1.0), 1, 0.1, 0.1, 0.1, 0.0
            );
        }
    }

    public void load(ValueInput input) {
        this.loveTicks = input.getIntOr("LoveTicks", 0);
        this.loveCooldown = input.getIntOr("LoveCooldown", 0);
        this.carryingRoe = input.getBooleanOr("CarryingRoe", false);
        this.canGrowUp = input.getBooleanOr("CanGrowUp", true);
        this.mateData = input.read("MateData", CompoundTag.CODEC).orElse(null);
        this.wasFed = input.getBooleanOr("WasFed", false);
    }

    public void save(ValueOutput output) {
        output.putInt("LoveTicks", this.loveTicks);
        output.putInt("LoveCooldown", this.loveCooldown);
        output.putBoolean("CarryingRoe", this.carryingRoe);
        output.putBoolean("CanGrowUp", this.canGrowUp);
        output.storeNullable("MateData", CompoundTag.CODEC, this.mateData);
        output.putBoolean("WasFed", this.wasFed);
    }
}
