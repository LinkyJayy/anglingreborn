package com.eightsidedsquare.angling.client.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jspecify.annotations.Nullable;

/** Reads a color from the data of the mob inside a bucket. */
public record BucketEntityTint(String key, int defaultColor) implements ItemTintSource {
    public static final MapCodec<BucketEntityTint> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Codec.STRING.fieldOf("key").forGetter(BucketEntityTint::key),
                ExtraCodecs.RGB_COLOR_CODEC.optionalFieldOf("default", -1).forGetter(BucketEntityTint::defaultColor)
            )
            .apply(instance, BucketEntityTint::new)
    );

    static CompoundTag getBucketNbt(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY);
        return data.isEmpty() ? new CompoundTag() : data.copyTag();
    }

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity owner) {
        return ARGB.opaque(getBucketNbt(stack).getIntOr(this.key, this.defaultColor));
    }

    @Override
    public MapCodec<BucketEntityTint> type() {
        return CODEC;
    }
}
