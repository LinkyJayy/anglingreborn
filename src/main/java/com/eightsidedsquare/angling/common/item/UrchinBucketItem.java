package com.eightsidedsquare.angling.common.item;

import com.eightsidedsquare.angling.core.AnglingBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

public class UrchinBucketItem extends BlockItem {
    public UrchinBucketItem(Item.Properties settings) {
        super(AnglingBlocks.URCHIN, settings);
    }

    @Override
    public InteractionResult place(BlockPlaceContext ctx) {
        InteractionResult result = super.place(ctx);
        if (result.consumesAction() && ctx.getLevel() instanceof ServerLevel world) {
            BlockPos pos = ctx.getClickedPos();
            world.scheduleTick(pos, world.getFluidState(pos).getType(), 1);
            Player player = ctx.getPlayer();
            if (player != null && !player.hasInfiniteMaterials()) {
                ItemStack bucket = new ItemStack(Items.BUCKET);
                if (player.getItemInHand(ctx.getHand()).isEmpty()) {
                    player.setItemInHand(ctx.getHand(), bucket);
                } else if (!player.addItem(bucket)) {
                    player.drop(bucket, false, Prediction.SERVER_ONLY);
                }
            }
        }

        return result;
    }

    @Override
    protected Holder<SoundEvent> getPlaceSound(BlockSoundSet sounds) {
        return BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.BUCKET_EMPTY);
    }
}
