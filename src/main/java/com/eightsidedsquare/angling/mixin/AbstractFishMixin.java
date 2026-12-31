package com.eightsidedsquare.angling.mixin;

import com.eightsidedsquare.angling.common.entity.ai.FishLayRoeGoal;
import com.eightsidedsquare.angling.common.entity.ai.FishMateGoal;
import com.eightsidedsquare.angling.common.entity.util.FishSpawningComponent;
import com.eightsidedsquare.angling.common.entity.util.FishSpawningHolder;
import com.eightsidedsquare.angling.core.AnglingItems;
import com.eightsidedsquare.angling.core.tags.AnglingEntityTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFish.class)
public abstract class AbstractFishMixin extends WaterAnimal implements FishSpawningHolder {
    @Unique
    private final FishSpawningComponent angling$fishSpawning = new FishSpawningComponent((AbstractFish)(Object)this);

    protected AbstractFishMixin(EntityType<? extends WaterAnimal> type, Level level) {
        super(type, level);
    }

    @Override
    public FishSpawningComponent angling$getFishSpawning() {
        return this.angling$fishSpawning;
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void angling$tickFishSpawning(CallbackInfo ci) {
        this.angling$fishSpawning.tick();
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void angling$saveFishSpawning(ValueOutput output, CallbackInfo ci) {
        this.angling$fishSpawning.save(output.child(FishSpawningComponent.KEY));
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void angling$loadFishSpawning(ValueInput input, CallbackInfo ci) {
        input.child(FishSpawningComponent.KEY).ifPresent(this.angling$fishSpawning::load);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void angling$registerSpawningGoals(CallbackInfo ci) {
        if (this.is(AnglingEntityTypeTags.SPAWNING_FISH)) {
            this.goalSelector.addGoal(1, new FishLayRoeGoal(this));
            this.goalSelector.addGoal(3, new FishMateGoal(this));
        }
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void angling$feedWorm(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack stack = player.getItemInHand(hand);
        FishSpawningComponent component = this.angling$fishSpawning;
        if (stack.is(AnglingItems.WORM) && !component.hasCooldown() && !component.isInLove() && this.is(AnglingEntityTypeTags.SPAWNING_FISH)) {
            if (!this.level().isClientSide()) {
                stack.consume(1, player);
                component.setLoveTicks(600);
                component.setWasFed(true);
                component.createHeartParticles();
            }

            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }
}
