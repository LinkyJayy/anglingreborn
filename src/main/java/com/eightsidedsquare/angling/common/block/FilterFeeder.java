package com.eightsidedsquare.angling.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

public interface FilterFeeder {
    void onFeed(BlockPos var1, BlockState var2, ServerLevel var3);

    default void createFedParticles(int count, BlockPos pos, ServerLevel world) {
        world.sendParticles(
            ParticleTypes.HAPPY_VILLAGER,
            (double)pos.getX() + 0.5,
            (double)pos.getY() + 0.5,
            (double)pos.getZ() + 0.5,
            count,
            0.25,
            0.25,
            0.25,
            0.0
        );
    }
}
