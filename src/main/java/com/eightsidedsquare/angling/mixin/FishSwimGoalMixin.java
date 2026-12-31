package com.eightsidedsquare.angling.mixin;

import com.eightsidedsquare.angling.common.entity.util.FishSpawningComponent;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.entity.animal.fish.AbstractFish$FishSwimGoal")
public abstract class FishSwimGoalMixin {
    @Shadow
    @Final
    private AbstractFish fish;

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void angling$stayWhenCarryingRoe(CallbackInfoReturnable<Boolean> cir) {
        if (FishSpawningComponent.get(this.fish).isCarryingRoe()) {
            cir.setReturnValue(false);
        }
    }
}
