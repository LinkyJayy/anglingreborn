package com.eightsidedsquare.angling.core;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public class AnglingParticles {
    public static final SimpleParticleType ALGAE = register("algae");
    public static final SimpleParticleType WORM = register("worm");

    private static SimpleParticleType register(String name) {
        return Registry.register(BuiltInRegistries.PARTICLE_TYPE, AnglingMod.id(name), FabricParticleTypes.simple(true));
    }

    public static void init() {
    }
}
