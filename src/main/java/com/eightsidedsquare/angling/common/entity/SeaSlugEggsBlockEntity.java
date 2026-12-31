package com.eightsidedsquare.angling.common.entity;

import com.eightsidedsquare.angling.common.entity.util.SeaSlugColor;
import com.eightsidedsquare.angling.common.entity.util.SeaSlugPattern;
import com.eightsidedsquare.angling.core.AnglingEntities;
import com.eightsidedsquare.angling.core.AnglingSounds;
import com.eightsidedsquare.angling.core.AnglingUtil;
import net.fabricmc.fabric.api.blockgetter.v2.RenderDataBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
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

public class SeaSlugEggsBlockEntity extends BlockEntity implements RenderDataBlockEntity {
    private static final int DEFAULT_COLOR = SeaSlugColor.IVORY.color();
    private int color;
    private CompoundTag parentData;
    private CompoundTag mateData;

    public SeaSlugEggsBlockEntity(BlockPos pos, BlockState state) {
        super(AnglingEntities.SEA_SLUG_EGGS, pos, state);
        this.setColor(SeaSlugColor.IVORY);
        this.setParentsData(new CompoundTag(), new CompoundTag());
    }

    public void setParentsData(CompoundTag parentData, CompoundTag mateData) {
        this.parentData = parentData;
        this.mateData = mateData;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public void setColor(SeaSlugColor color) {
        this.color = color.color();
    }

    public void readFrom(ItemStack stack) {
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data != null) {
            this.setColor(data.copyTagWithoutId().getIntOr("Color", DEFAULT_COLOR));
        }
    }

    private SeaSlugColor pickColor(ServerLevel world, RandomSource random, boolean base) {
        String key = base ? "BaseColor" : "PatternColor";
        if (random.nextInt(16) == 0) {
            TagKey<SeaSlugColor> tag = base ? SeaSlugColor.Tag.BASE_COLORS : SeaSlugColor.Tag.PATTERN_COLORS;
            return AnglingUtil.getRandomTagValue(world, tag, random);
        } else {
            return SeaSlugColor.fromId((random.nextBoolean() ? this.parentData : this.mateData).getStringOr(key, ""));
        }
    }

    private SeaSlugPattern pickPattern(ServerLevel world, RandomSource random) {
        return random.nextInt(16) == 0
            ? AnglingUtil.getRandomTagValue(world, SeaSlugPattern.Tag.NATURAL_PATTERNS, random)
            : SeaSlugPattern.fromId((random.nextBoolean() ? this.parentData : this.mateData).getStringOr("Pattern", ""));
    }

    public void hatch(ServerLevel world) {
        RandomSource random = world.getRandom();
        int count = random.nextIntBetweenInclusive(1, 3);
        if (!this.mateData.isEmpty() && !this.parentData.isEmpty()) {
            for (int i = 0; i < count; i++) {
                SeaSlugEntity entity = AnglingEntities.SEA_SLUG.create(world, EntitySpawnReason.BREEDING);
                if (entity != null) {
                    entity.setBaseColor(this.pickColor(world, random, true));
                    entity.setPatternColor(this.pickColor(world, random, false));
                    entity.setPattern(this.pickPattern(world, random));
                    entity.setBioluminescent((random.nextBoolean() ? this.parentData : this.mateData).getBooleanOr("Bioluminescent", false));
                    entity.setLoveCooldown(3000);
                    entity.setYBodyRot((float)random.nextIntBetweenInclusive(-180, 180));
                    entity.setYHeadRot(entity.yBodyRot);
                    entity.setPosRaw(
                        (double)this.worldPosition.getX() + 0.5, (double)this.worldPosition.getY() + 0.1, (double)this.worldPosition.getZ() + 0.5
                    );
                    entity.setFromBucket(true);
                    world.addFreshEntity(entity);
                }
            }
        }

        world.setBlockAndUpdate(this.worldPosition, Blocks.WATER.defaultBlockState());
        world.playSound(null, this.worldPosition, AnglingSounds.BLOCK_SEA_SLUG_EGGS_HATCH, SoundSource.BLOCKS, 1.0F, 1.0F);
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

    @Nullable
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("Color", this.color);
        output.store("ParentData", CompoundTag.CODEC, this.parentData);
        output.store("MateData", CompoundTag.CODEC, this.mateData);
    }
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        TagValueOutput output = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
        this.saveAdditional(output);
        components.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(this.getType(), output.buildResult()));
    }

    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.setColor(input.getIntOr("Color", DEFAULT_COLOR));
        this.setParentsData(
            input.read("ParentData", CompoundTag.CODEC).orElseGet(CompoundTag::new), input.read("MateData", CompoundTag.CODEC).orElseGet(CompoundTag::new)
        );
        if (this.level != null && this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    public Object getRenderData() {
        return this.color;
    }
}
