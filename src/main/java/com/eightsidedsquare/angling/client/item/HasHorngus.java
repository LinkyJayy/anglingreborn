package com.eightsidedsquare.angling.client.item;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Whether the dongfish in a bucket still has its horngus. */
public record HasHorngus() implements ConditionalItemModelProperty {
    public static final MapCodec<HasHorngus> CODEC = MapCodec.unit(new HasHorngus());

    @Override
    public boolean get(ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
        return BucketEntityTint.getBucketNbt(stack).getBooleanOr("HasHorngus", true);
    }

    @Override
    public MapCodec<HasHorngus> type() {
        return CODEC;
    }
}
