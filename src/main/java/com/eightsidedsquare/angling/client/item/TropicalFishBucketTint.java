package com.eightsidedsquare.angling.client.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public record TropicalFishBucketTint(boolean pattern) implements ItemTintSource {
    public static final MapCodec<TropicalFishBucketTint> CODEC = Codec.BOOL
        .fieldOf("pattern")
        .xmap(TropicalFishBucketTint::new, TropicalFishBucketTint::pattern);

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity owner) {
        DyeColor color = this.pattern
            ? stack.getOrDefault(DataComponents.TROPICAL_FISH_PATTERN_COLOR, DyeColor.WHITE)
            : stack.getOrDefault(DataComponents.TROPICAL_FISH_BASE_COLOR, DyeColor.ORANGE);
        return ARGB.opaque(CommonColors.TEXTURE_TINT_COLORS.pick(color));
    }

    @Override
    public MapCodec<TropicalFishBucketTint> type() {
        return CODEC;
    }
}
