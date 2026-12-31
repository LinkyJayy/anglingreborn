package com.eightsidedsquare.angling.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;

/** A worm that sticks its head out of the ground. */
public class WormParticle extends SingleQuadParticle {
    private final SpriteSet sprites;

    protected WormParticle(ClientLevel world, double x, double y, double z, SpriteSet sprites) {
        super(world, x, y, z, sprites.first());
        this.sprites = sprites;
        this.quadSize = 0.3F;
        this.setLifetime(200);
    }

    @Override
    public SingleQuadParticle.FacingCameraMode getFacingCameraMode() {
        return SingleQuadParticle.FacingCameraMode.LOOKAT_Y;
    }

    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    @Override
    public void tick() {
        if (this.age <= 10) {
            this.setParticleSpeed(0.0, 0.023F, 0.0);
        } else if (this.age >= this.lifetime - 10) {
            this.setParticleSpeed(0.0, -0.023F, 0.0);
        } else {
            this.setParticleSpeed(0.0, 0.0, 0.0);
        }

        super.tick();
        BlockPos ground = BlockPos.containing(this.x, this.y - 0.5, this.z);
        if (!Block.isFaceFull(this.level.getBlockState(ground).getBlockSupportShape(this.level, ground), Direction.UP)) {
            this.remove();
        }

        this.setSpriteFromAge(this.sprites);
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(
            SimpleParticleType options, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, RandomSource random
        ) {
            return new WormParticle(world, x, y, z, this.sprites);
        }
    }
}
