package com.eightsidedsquare.angling.common.entity.util;

import com.eightsidedsquare.angling.core.AnglingMod;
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
import org.jspecify.annotations.Nullable;

public record SeaSlugPattern(@Nullable Identifier texture) {
    private static final Map<SeaSlugPattern, Identifier> PATTERNS = new LinkedHashMap<>();
    public static final SeaSlugPattern NONE = create("none", true);
    public static final SeaSlugPattern STRIPES = create("stripes", false);
    public static final SeaSlugPattern SQUIGGLES = create("squiggles", false);
    public static final SeaSlugPattern SPOTS = create("spots", false);
    public static final SeaSlugPattern RINGS = create("rings", false);
    public static final Registry<SeaSlugPattern> REGISTRY = FabricRegistryBuilder.createDefaulted(
            SeaSlugPattern.class, AnglingMod.id("sea_slug_pattern"), AnglingMod.id("none")
        )
        .attribute(RegistryAttribute.SYNCED)
        .buildAndRegister();
    public static final EntityDataSerializer<SeaSlugPattern> TRACKED_DATA_HANDLER = EntityDataSerializer.forValueType(ByteBufCodecs.registry(REGISTRY.key()));

    public String getTranslationKey() {
        return "sea_slug_pattern." + this.getId().getNamespace() + "." + this.getId().getPath();
    }

    public Identifier getId() {
        return REGISTRY.getKey(this);
    }

    public static SeaSlugPattern fromId(String id) {
        return fromId(Identifier.tryParse(id));
    }

    public static SeaSlugPattern fromId(Identifier id) {
        return REGISTRY.getValue(id);
    }

    private static SeaSlugPattern create(String name, boolean empty) {
        SeaSlugPattern pattern = new SeaSlugPattern(empty ? null : AnglingMod.id("textures/entity/sea_slug/" + name + ".png"));
        PATTERNS.put(pattern, AnglingMod.id(name));
        return pattern;
    }

    public static void init() {
        FabricEntityDataRegistry.register(AnglingMod.id("sea_slug_pattern"), TRACKED_DATA_HANDLER);
        PATTERNS.keySet().forEach(variant -> Registry.register(REGISTRY, PATTERNS.get(variant), variant));
    }

    public static class Tag {
        public static final TagKey<SeaSlugPattern> NATURAL_PATTERNS = of("natural_patterns");

        private static TagKey<SeaSlugPattern> of(String id) {
            return of(AnglingMod.id(id));
        }

        public static TagKey<SeaSlugPattern> of(Identifier id) {
            return TagKey.create(SeaSlugPattern.REGISTRY.key(), id);
        }
    }
}
