package com.eightsidedsquare.angling.common.entity;

import com.eightsidedsquare.angling.common.entity.util.FishVariantInheritance;
import com.eightsidedsquare.angling.core.AnglingEntities;
import com.eightsidedsquare.angling.core.AnglingSounds;
import java.util.Optional;
import net.fabricmc.fabric.api.blockgetter.v2.RenderDataBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class RoeBlockEntity extends BlockEntity implements RenderDataBlockEntity {
    private static final int DEFAULT_COLOR = 16777215;
    private int primaryColor;
    private int secondaryColor;
    private CompoundTag parentData;
    private CompoundTag mateData;
    private String entityType;

    public RoeBlockEntity(BlockPos pos, BlockState state) {
        super(AnglingEntities.ROE, pos, state);
        this.setColors(16777215, 16777215);
        this.setEntityType(EntityTypes.COD);
        this.setParentsData(new CompoundTag(), new CompoundTag());
    }

    public void setParentsData(CompoundTag parentData, CompoundTag mateData) {
        this.parentData = parentData;
        this.mateData = mateData;
    }

    public void setColors(int primaryColor, int secondaryColor) {
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
    }

    public void setEntityType(EntityType<?> entityType) {
        this.entityType = BuiltInRegistries.ENTITY_TYPE.getKey(entityType).toString();
    }

    public Optional<EntityType<?>> getEntityType() {
        return Optional.ofNullable(Identifier.tryParse(this.entityType)).flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional);
    }

    public void readFrom(ItemStack stack) {
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data != null) {
            CompoundTag nbt = data.copyTagWithoutId();
            this.setColors(nbt.getIntOr("PrimaryColor", DEFAULT_COLOR), nbt.getIntOr("SecondaryColor", DEFAULT_COLOR));
        }
    }

    public void hatch(ServerLevel world) {
        RandomSource random = world.getRandom();
        int count = random.nextIntBetweenInclusive(2, 5);
        this.getEntityType()
            .ifPresent(
                type -> {
                    FishVariantInheritance inheritance = FishVariantInheritance.getVariantInheritance(type);

                    for (int i = 0; i < count; i++) {
                        FryEntity entity = AnglingEntities.FRY.create(world, EntitySpawnReason.BREEDING);
                        if (entity != null) {
                            entity.setPersistenceRequired();
                            entity.setGrowUpTo(this.entityType);
                            entity.setColor(random.nextBoolean() ? this.primaryColor : this.secondaryColor);
                            entity.setPosRaw(
                                (double)this.worldPosition.getX() + 0.5 + random.nextGaussian() * 0.1,
                                (double)this.worldPosition.getY() + 0.25,
                                (double)this.worldPosition.getZ() + 0.5 + random.nextGaussian() * 0.1
                            );
                            entity.setYRot(random.nextFloat() * 360.0F - 180.0F);
                            entity.setVariant(inheritance.getChild(this.parentData, this.mateData, world));
                            world.addFreshEntity(entity);
                        }
                    }

                    world.setBlockAndUpdate(this.worldPosition, Blocks.WATER.defaultBlockState());
                    world.playSound(null, this.worldPosition, AnglingSounds.BLOCK_ROE_HATCH, SoundSource.BLOCKS, 1.0F, 1.0F);
                    world.sendParticles(
                        new BlockParticleOption(ParticleTypes.BLOCK, this.getBlockState()),
                        (double)this.worldPosition.getX() + 0.5,
                        (double)this.worldPosition.getY(),
                        (double)this.worldPosition.getZ() + 0.5,
                        20,
                        0.25,
                        0.05,
                        0.25,
                        0.0
                    );
                }
            );
    }

    @Nullable
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("PrimaryColor", this.primaryColor);
        output.putInt("SecondaryColor", this.secondaryColor);
        output.store("ParentData", CompoundTag.CODEC, this.parentData);
        output.store("MateData", CompoundTag.CODEC, this.mateData);
        output.putString("EntityType", this.entityType);
    }
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        TagValueOutput output = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
        this.saveAdditional(output);
        components.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(this.getType(), output.buildResult()));
    }

    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.setColors(input.getIntOr("PrimaryColor", DEFAULT_COLOR), input.getIntOr("SecondaryColor", DEFAULT_COLOR));
        this.setParentsData(
            input.read("ParentData", CompoundTag.CODEC).orElseGet(CompoundTag::new), input.read("MateData", CompoundTag.CODEC).orElseGet(CompoundTag::new)
        );
        this.entityType = input.getStringOr("EntityType", this.entityType);
        if (this.level != null && this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    public Object getRenderData() {
        return new Colors(this.primaryColor, this.secondaryColor);
    }

    public record Colors(int primary, int secondary) {
    }
}
