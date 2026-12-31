package com.eightsidedsquare.angling.mixin;

import com.eightsidedsquare.angling.common.entity.util.FishSpawningComponent;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractSchoolingFish.class)
public abstract class AbstractSchoolingFishMixin {
    @Inject(method = "isFollower", at = @At("HEAD"), cancellable = true)
    private void angling$leaveSchoolToSpawn(CallbackInfoReturnable<Boolean> cir) {
        FishSpawningComponent component = FishSpawningComponent.get((AbstractSchoolingFish)(Object)this);
        if (component.isInLove() || component.isCarryingRoe()) {
            cir.setReturnValue(false);
        }
    }
}
