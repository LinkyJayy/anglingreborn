package com.eightsidedsquare.angling.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;

public class AlgaeParticle extends SingleQuadParticle {
    private static final int[] COLORS = {7973669, 6133281, 4292636, 2386455};

    protected AlgaeParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, TextureAtlasSprite sprite) {
        super(world, x, y, z, velocityX, velocityY, velocityZ, sprite);
        this.xd = velocityX;
        this.yd = velocityY;
        this.zd = velocityZ;
        this.lifetime = this.random.nextIntBetweenInclusive(60, 120);
        int color = COLORS[this.random.nextInt(COLORS.length)];
        this.setColor(ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color));
        this.setAlpha(0.5F);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.removed && !this.level.getFluidState(BlockPos.containing(this.x, this.y, this.z)).is(FluidTags.WATER)) {
            this.remove();
        }
    }

    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(
            SimpleParticleType options, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, RandomSource random
        ) {
            return new AlgaeParticle(world, x, y, z, velocityX, velocityY, velocityZ, this.sprites.get(random));
        }
    }
}
