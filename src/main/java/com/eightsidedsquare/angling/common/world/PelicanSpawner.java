package com.eightsidedsquare.angling.common.world;

import com.eightsidedsquare.angling.common.entity.PelicanEntity;
import com.eightsidedsquare.angling.core.AnglingEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.gamerules.GameRules;

public class PelicanSpawner {
    private int cooldown;
    private static final int RADIUS = 32;

    public void tick(ServerLevel world) {
        if (world.dimensionType().hasSkyLight() && world.getGameRules().get(GameRules.SPAWN_MOBS) && --this.cooldown <= 0) {
            this.cooldown = 2400;
            RandomSource random = world.getRandom();
            if (world.isBrightOutside() && random.nextInt(16) == 0) {
                for (ServerPlayer player : world.getPlayers(p -> !p.isSpectator())) {
                    BlockPos spawnPos = player.blockPosition()
                        .offset(random.nextIntBetweenInclusive(-32, 32), random.nextIntBetweenInclusive(20, 35), random.nextIntBetweenInclusive(-32, 32));
                    PelicanEntity entity;
                    if (world.canSeeSky(spawnPos)
                        && NaturalSpawner.isValidEmptySpawnBlock(world, spawnPos, world.getBlockState(spawnPos), world.getFluidState(spawnPos), AnglingEntities.PELICAN)
                        && this.playerHasEntityBucketItem(player)
                        && (entity = AnglingEntities.PELICAN.create(world, EntitySpawnReason.NATURAL)) != null) {
                        entity.snapTo(spawnPos, 0.0F, 0.0F);
                        entity.finalizeSpawn(world, world.getCurrentDifficultyAt(spawnPos), EntitySpawnReason.NATURAL, null);
                        world.addFreshEntityWithPassengers(entity);
                    }
                }
            }
        }
    }

    private boolean playerHasEntityBucketItem(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).getItem() instanceof MobBucketItem) {
                return true;
            }
        }

        return false;
    }
}
