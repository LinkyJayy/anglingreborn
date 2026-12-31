package com.eightsidedsquare.angling.common.item;

import com.eightsidedsquare.angling.common.entity.util.CrabVariant;
import com.eightsidedsquare.angling.common.entity.util.SeaSlugColor;
import com.eightsidedsquare.angling.common.entity.util.SeaSlugPattern;
import com.eightsidedsquare.angling.common.entity.util.SunfishVariant;
import com.eightsidedsquare.angling.core.AnglingItems;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.material.Fluid;

/** Describes the variant of the mob inside the bucket. */
public class AnglingMobBucketItem extends MobBucketItem {
    public AnglingMobBucketItem(EntityType<? extends Mob> type, Fluid content, SoundEvent emptySound, Item.Properties settings) {
        super(type, content, emptySound, settings);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        CustomData data = stack.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY);
        if (data.isEmpty()) {
            return;
        }

        CompoundTag nbt = data.copyTag();
        if (stack.is(AnglingItems.SUNFISH_BUCKET)) {
            nbt.getString("BucketVariantTag").ifPresent(id -> append(tooltip, SunfishVariant.fromId(id).getTranslationKey()));
        } else if (stack.is(AnglingItems.CRAB_BUCKET)) {
            nbt.getString("Variant").ifPresent(id -> append(tooltip, CrabVariant.fromId(id).getTranslationKey()));
        } else if (stack.is(AnglingItems.SEA_SLUG_BUCKET)) {
            nbt.getString("Pattern").map(SeaSlugPattern::fromId).ifPresent(pattern -> {
                String baseColor = nbt.getStringOr("BaseColor", "");
                String patternColor = nbt.getStringOr("PatternColor", "");
                MutableComponent colors = Component.translatable(SeaSlugColor.fromId(baseColor).getTranslationKey());
                if (!pattern.equals(SeaSlugPattern.NONE)) {
                    append(tooltip, pattern.getTranslationKey());
                    if (!baseColor.equals(patternColor)) {
                        colors.append(", ").append(Component.translatable(SeaSlugColor.fromId(patternColor).getTranslationKey()));
                    }
                }

                tooltip.accept(colors.withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY));
                if (nbt.getBooleanOr("Bioluminescent", false)) {
                    append(tooltip, "item.angling.sea_slug_bucket.bioluminescent");
                }
            });
        }
    }

    private static void append(Consumer<Component> tooltip, String key) {
        tooltip.accept(Component.translatable(key).withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY));
    }
}
