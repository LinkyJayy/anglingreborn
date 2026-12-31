package com.eightsidedsquare.angling.common.item;

import com.eightsidedsquare.angling.common.entity.util.EntityColors;
import com.eightsidedsquare.angling.core.AnglingEntities;
import com.eightsidedsquare.angling.core.AnglingItems;
import com.eightsidedsquare.angling.core.tags.AnglingEntityTypeTags;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class RoeBlockItem extends BlockItem {
    public RoeBlockItem(Block block, Item.Properties settings) {
        super(block, settings);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data != null) {
            data.copyTagWithoutId()
                .getString("EntityType")
                .map(Identifier::tryParse)
                .flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional)
                .ifPresent(type -> tooltip.accept(type.getDescription().copy().withStyle(ChatFormatting.GRAY)));
        }
    }

    /** One stack of roe for every fish that can lay it. */
    public static Collection<ItemStack> getCreativeStacks() {
        List<ItemStack> stacks = new ArrayList<>();
        for (Holder<EntityType<?>> type : BuiltInRegistries.ENTITY_TYPE.getTagOrEmpty(AnglingEntityTypeTags.SPAWNING_FISH)) {
            int color = EntityColors.get(type.value());
            CompoundTag nbt = new CompoundTag();
            nbt.putInt("PrimaryColor", color);
            nbt.putInt("SecondaryColor", color);
            nbt.putString("EntityType", BuiltInRegistries.ENTITY_TYPE.getKey(type.value()).toString());
            ItemStack stack = new ItemStack(AnglingItems.ROE);
            stack.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(AnglingEntities.ROE, nbt));
            stacks.add(stack);
        }

        return stacks;
    }
}
