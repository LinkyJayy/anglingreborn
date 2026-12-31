package com.eightsidedsquare.angling.common.item;

import com.eightsidedsquare.angling.core.AnglingBlocks;
import com.eightsidedsquare.angling.core.AnglingSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class WormItem extends Item {
    public WormItem(Item.Properties settings) {
        super(settings);
    }

    private InteractionResult addWorms(BlockState state, BlockPos pos, ItemStack stack, Level world, @Nullable Player player) {
        if (world.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        stack.consume(1, player);
        world.setBlockAndUpdate(pos, state);
        world.playSound(
            null, pos, AnglingSounds.ITEM_WORM_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        return InteractionResult.SUCCESS;
    }

    public InteractionResult useOn(UseOnContext ctx) {
        BlockPos pos = ctx.getClickedPos();
        Level world = ctx.getLevel();
        BlockState state = world.getBlockState(pos);
        ItemStack stack = ctx.getItemInHand();
        if (state.is(Blocks.DIRT)) {
            return this.addWorms(AnglingBlocks.WORMY_DIRT.defaultBlockState(), pos, stack, world, ctx.getPlayer());
        } else {
            return state.is(Blocks.MUD) ? this.addWorms(AnglingBlocks.WORMY_MUD.defaultBlockState(), pos, stack, world, ctx.getPlayer()) : super.useOn(ctx);
        }
    }
}
