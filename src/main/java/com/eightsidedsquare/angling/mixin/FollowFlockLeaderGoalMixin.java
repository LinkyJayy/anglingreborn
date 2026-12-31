package com.eightsidedsquare.angling.mixin;

import com.eightsidedsquare.angling.common.entity.util.FishSpawningComponent;
import net.minecraft.world.entity.ai.goal.FollowFlockLeaderGoal;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FollowFlockLeaderGoal.class)
public abstract class FollowFlockLeaderGoalMixin {
    @Shadow
    @Final
    private AbstractSchoolingFish mob;

    @Inject(method = {"canUse", "canContinueToUse"}, at = @At("HEAD"), cancellable = true)
    private void angling$leaveSchoolToSpawn(CallbackInfoReturnable<Boolean> cir) {
        FishSpawningComponent component = FishSpawningComponent.get(this.mob);
        if (component.isInLove() || component.isCarryingRoe()) {
            cir.setReturnValue(false);
        }
    }
}
