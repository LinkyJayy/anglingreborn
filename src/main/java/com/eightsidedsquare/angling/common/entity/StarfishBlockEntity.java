package com.eightsidedsquare.angling.common.entity;

import com.eightsidedsquare.angling.common.block.StarfishBlock;
import com.eightsidedsquare.angling.core.AnglingEntities;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.util.GeckoLibUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class StarfishBlockEntity extends BlockEntity implements GeoBlockEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private double randomRotation;
    private int color;
    private boolean rainbow;

    public StarfishBlockEntity(BlockPos pos, BlockState state) {
        super(AnglingEntities.STARFISH, pos, state);
        this.rainbow = false;
        this.setColor(16777215);
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar data) {
        data.add(new AnimationController<>("controller", 0, this::controller));
    }

    private PlayState controller(AnimationTest<GeoAnimatable> event) {
        if (((StarfishBlock)this.getBlockState().getBlock()).isDead()) {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.starfish.dead"));
        } else {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("animation.starfish.idle"));
        }

        return PlayState.CONTINUE;
    }

    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Nullable
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putDouble("RandomRotation", this.randomRotation);
        output.putInt("Color", this.color);
        output.putBoolean("Rainbow", this.rainbow);
    }

    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        CompoundTag nbt = new CompoundTag();
        nbt.putInt("Color", this.color);
        nbt.putBoolean("Rainbow", this.rainbow);
        components.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(this.getType(), nbt));
    }

    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.randomRotation = input.getDoubleOr("RandomRotation", this.randomRotation);
        this.color = input.getIntOr("Color", 16777215);
        this.rainbow = input.getBooleanOr("Rainbow", false);
    }

    public double getRandomRotation() {
        return this.randomRotation;
    }

    public void setRandomRotation(double randomRotation) {
        this.randomRotation = randomRotation;
    }

    public void setRainbow(boolean rainbow) {
        this.rainbow = rainbow;
    }

    public boolean isRainbow() {
        return this.rainbow;
    }

    public int getColor() {
        return this.color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public Vec3i getRotation() {
        BlockState state = this.getBlockState();

        return switch (state.getValue(BlockStateProperties.FACING)) {
            case NORTH -> new Vec3i(-90, 0, 0);
            case EAST -> new Vec3i(0, -90, -90);
            case SOUTH -> new Vec3i(90, 0, 180);
            case WEST -> new Vec3i(0, 90, 90);
            case UP -> Vec3i.ZERO;
            case DOWN -> new Vec3i(180, 180, 0);
        };
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
