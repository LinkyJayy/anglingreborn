package com.eightsidedsquare.angling.client.item;

import com.eightsidedsquare.angling.common.entity.util.SeaSlugColor;
import com.eightsidedsquare.angling.common.entity.util.SeaSlugPattern;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public record SeaSlugBucketTint(boolean pattern) implements ItemTintSource {
    private static final int DEFAULT_BASE_COLOR = 7294519;
    private static final int DEFAULT_PATTERN_COLOR = 16726016;
    public static final MapCodec<SeaSlugBucketTint> CODEC = Codec.BOOL.fieldOf("pattern").xmap(SeaSlugBucketTint::new, SeaSlugBucketTint::pattern);

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity owner) {
        CompoundTag nbt = BucketEntityTint.getBucketNbt(stack);
        boolean hasPattern = !nbt.getString("Pattern").map(SeaSlugPattern::fromId).filter(SeaSlugPattern.NONE::equals).isPresent();
        return ARGB.opaque(
            this.pattern && hasPattern
                ? nbt.getString("PatternColor").map(SeaSlugColor::fromId).map(SeaSlugColor::color).orElse(DEFAULT_PATTERN_COLOR)
                : nbt.getString("BaseColor").map(SeaSlugColor::fromId).map(SeaSlugColor::color).orElse(DEFAULT_BASE_COLOR)
        );
    }

    @Override
    public MapCodec<SeaSlugBucketTint> type() {
        return CODEC;
    }
}
