package com.eightsidedsquare.angling.mixin;

import com.eightsidedsquare.angling.common.entity.util.FishSpawningComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Tadpole.class)
public abstract class TadpoleMixin {
    @Inject(method = "ageUp()V", at = @At("HEAD"), cancellable = true)
    private void angling$preventGrowth(CallbackInfo ci) {
        if (!FishSpawningComponent.get((Tadpole)(Object)this).canGrowUp()) {
            ci.cancel();
        }
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void angling$feedFermentedSpiderEye(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack stack = player.getItemInHand(hand);
        FishSpawningComponent component = FishSpawningComponent.get((Tadpole)(Object)this);
        if (stack.is(Items.FERMENTED_SPIDER_EYE) && component.canGrowUp()) {
            stack.consume(1, player);
            component.setCanGrowUp(false);
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }
}
