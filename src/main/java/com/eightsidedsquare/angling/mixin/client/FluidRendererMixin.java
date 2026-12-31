package com.eightsidedsquare.angling.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Hides the faces of water that touch glass, so aquariums look clear. */
@Mixin(FluidRenderer.class)
public abstract class FluidRendererMixin {
    @WrapOperation(
        method = "tesselate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/block/FluidRenderer;shouldRenderFace(Lnet/minecraft/world/level/material/FluidState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/material/FluidState;)Z"
        )
    )
    private boolean angling$cullWaterBehindGlass(
        FluidState fluidState,
        BlockState blockState,
        Direction direction,
        FluidState neighborFluidState,
        Operation<Boolean> original,
        @Local(argsOnly = true) BlockAndTintGetter level,
        @Local(argsOnly = true) BlockPos pos
    ) {
        return original.call(fluidState, blockState, direction, neighborFluidState)
            && !(fluidState.is(FluidTags.WATER) && level.getBlockState(pos.relative(direction)).is(ConventionalBlockTags.GLASS_BLOCKS));
    }
}
