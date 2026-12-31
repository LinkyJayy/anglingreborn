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

public record SunfishVariant(Identifier texture) {
    private static final Map<SunfishVariant, Identifier> VARIANTS = new LinkedHashMap<>();
    public static final SunfishVariant PUMPKINSEED = create("pumpkinseed");
    public static final SunfishVariant LONGEAR = create("longear");
    public static final SunfishVariant BLUEGILL = create("bluegill");
    public static final SunfishVariant REDBREAST = create("redbreast");
    public static final SunfishVariant GREEN = create("green");
    public static final SunfishVariant WARMOUTH = create("warmouth");
    public static final SunfishVariant BLUEGILL_AND_REDBREAST_HYBRID = create("bluegill_and_redbreast_hybrid");
    public static final SunfishVariant BLUEGILL_AND_PUMPKINSEED_HYBRID = create("bluegill_and_pumpkinseed_hybrid");
    public static final SunfishVariant DIANSUS_DIANSUR = create("diansus_diansur");
    public static final Registry<SunfishVariant> REGISTRY = FabricRegistryBuilder.createDefaulted(
            SunfishVariant.class, AnglingMod.id("sunfish_variant"), AnglingMod.id("pumpkinseed")
        )
        .attribute(RegistryAttribute.SYNCED)
        .buildAndRegister();
    public static final EntityDataSerializer<SunfishVariant> TRACKED_DATA_HANDLER = EntityDataSerializer.forValueType(ByteBufCodecs.registry(REGISTRY.key()));

    public static Identifier getId(SunfishVariant variant) {
        return REGISTRY.getKey(variant);
    }

    public static SunfishVariant fromId(String id) {
        return fromId(Identifier.tryParse(id));
    }

    public String getTranslationKey() {
        return "sunfish_variant." + getId(this).getNamespace() + "." + getId(this).getPath();
    }

    public static SunfishVariant fromId(Identifier id) {
        return REGISTRY.getValue(id);
    }

    private static SunfishVariant create(String name) {
        SunfishVariant variant = new SunfishVariant(AnglingMod.id("textures/entity/sunfish/" + name + ".png"));
        VARIANTS.put(variant, AnglingMod.id(name));
        return variant;
    }

    public static void init() {
        FabricEntityDataRegistry.register(AnglingMod.id("sunfish_variant"), TRACKED_DATA_HANDLER);
        VARIANTS.keySet().forEach(variant -> Registry.register(REGISTRY, VARIANTS.get(variant), variant));
    }

    public static class Tag {
        public static final TagKey<SunfishVariant> NATURAL_SUNFISH = of("natural_sunfish");
        public static final TagKey<SunfishVariant> PELICAN_BEAK_VARIANTS = of("pelican_beak_variants");

        private static TagKey<SunfishVariant> of(String id) {
            return of(AnglingMod.id(id));
        }

        public static TagKey<SunfishVariant> of(Identifier id) {
            return TagKey.create(SunfishVariant.REGISTRY.key(), id);
        }
    }
}
