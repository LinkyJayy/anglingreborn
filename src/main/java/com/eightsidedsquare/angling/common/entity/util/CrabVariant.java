package com.eightsidedsquare.angling.common.entity.util;

import com.eightsidedsquare.angling.core.AnglingMod;
import com.eightsidedsquare.angling.core.tags.AnglingBiomeTags;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityDataRegistry;
import net.minecraft.core.Registry;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public record CrabVariant(Identifier texture, TagKey<Biome> biomeTag) {
    private static final Map<CrabVariant, Identifier> VARIANTS = new LinkedHashMap<>();
    public static final CrabVariant DUNGENESS = create("dungeness", AnglingBiomeTags.DUNGENESS_CRAB_BIOMES);
    public static final CrabVariant GHOST = create("ghost", AnglingBiomeTags.GHOST_CRAB_BIOMES);
    public static final CrabVariant BLUE_CLAW = create("blue_claw", AnglingBiomeTags.BLUE_CLAW_CRAB_BIOMES);
    public static final Registry<CrabVariant> REGISTRY = FabricRegistryBuilder.createDefaulted(
            CrabVariant.class, AnglingMod.id("crab_variant"), AnglingMod.id("dungeness")
        )
        .attribute(RegistryAttribute.SYNCED)
        .buildAndRegister();
    public static final EntityDataSerializer<CrabVariant> TRACKED_DATA_HANDLER = EntityDataSerializer.forValueType(ByteBufCodecs.registry(REGISTRY.key()));

    public String getTranslationKey() {
        return "crab_variant." + this.getId().getNamespace() + "." + this.getId().getPath();
    }

    public Identifier getId() {
        return REGISTRY.getKey(this);
    }

    public static CrabVariant fromId(String id) {
        return fromId(Identifier.tryParse(id));
    }

    public static CrabVariant fromId(Identifier id) {
        return REGISTRY.getValue(id);
    }

    private static CrabVariant create(String name, TagKey<Biome> biomeTag) {
        CrabVariant pattern = new CrabVariant(AnglingMod.id("textures/entity/crab/" + name + ".png"), biomeTag);
        VARIANTS.put(pattern, AnglingMod.id(name));
        return pattern;
    }

    public static void init() {
        FabricEntityDataRegistry.register(AnglingMod.id("crab_variant"), TRACKED_DATA_HANDLER);
        VARIANTS.keySet().forEach(variant -> Registry.register(REGISTRY, VARIANTS.get(variant), variant));
    }

    public static class Tag {
        public static final TagKey<CrabVariant> NATURAL_VARIANTS = of("natural_variants");

        private static TagKey<CrabVariant> of(String id) {
            return of(AnglingMod.id(id));
        }

        public static TagKey<CrabVariant> of(Identifier id) {
            return TagKey.create(CrabVariant.REGISTRY.key(), id);
        }
    }
}
