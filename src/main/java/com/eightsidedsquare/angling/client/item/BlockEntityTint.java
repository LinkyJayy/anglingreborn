package com.eightsidedsquare.angling.client.item;

import com.eightsidedsquare.angling.client.renderer.RainbowColor;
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
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jspecify.annotations.Nullable;

/** Reads a color from the block entity data of an item. */
public record BlockEntityTint(String key, int defaultColor) implements ItemTintSource {
    public static final MapCodec<BlockEntityTint> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Codec.STRING.fieldOf("key").forGetter(BlockEntityTint::key),
                ExtraCodecs.RGB_COLOR_CODEC.optionalFieldOf("default", -1).forGetter(BlockEntityTint::defaultColor)
            )
            .apply(instance, BlockEntityTint::new)
    );

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity owner) {
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null) {
            return ARGB.opaque(this.defaultColor);
        }

        CompoundTag nbt = data.copyTagWithoutId();
        return nbt.getBooleanOr("Rainbow", false) ? RainbowColor.get() : ARGB.opaque(nbt.getIntOr(this.key, this.defaultColor));
    }

    @Override
    public MapCodec<BlockEntityTint> type() {
        return CODEC;
    }
}
