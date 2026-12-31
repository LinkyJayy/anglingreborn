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

public record SeaSlugColor(int color) {
    private static final Map<SeaSlugColor, Identifier> COLORS = new LinkedHashMap<>();
    public static final SeaSlugColor IVORY = create("ivory", 16777200);
    public static final SeaSlugColor ONYX = create("onyx", 3487801);
    public static final SeaSlugColor PERIWINKLE = create("periwinkle", 13421823);
    public static final SeaSlugColor BURGUNDY = create("burgundy", 8388640);
    public static final SeaSlugColor COQUELICOT = create("coquelicot", 16726016);
    public static final SeaSlugColor GAMBOGE = create("gamboge", 14981903);
    public static final SeaSlugColor JADE = create("jade", 43115);
    public static final SeaSlugColor MIDNIGHT = create("midnight", 7349872);
    public static final SeaSlugColor ULTRAMARINE = create("ultramarine", 4129023);
    public static final SeaSlugColor COFFEE = create("coffee", 7294519);
    public static final SeaSlugColor CELESTE = create("celeste", 11730943);
    public static final SeaSlugColor EGGPLANT = create("eggplant", 6373457);
    public static final SeaSlugColor OLIVINE = create("olivine", 10140019);
    public static final SeaSlugColor PEAR = create("pear", 13754929);
    public static final SeaSlugColor CYCLAMEN = create("cyclamen", 16084897);
    public static final SeaSlugColor AMBER = create("amber", 16743936);
    public static final SeaSlugColor IRIS = create("iris", 5918671);
    public static final SeaSlugColor ORCHID = create("orchid", 0xA7116D);
    public static final SeaSlugColor FOLLY = create("folly", 16711754);
    public static final Registry<SeaSlugColor> REGISTRY = FabricRegistryBuilder.createDefaulted(
            SeaSlugColor.class, AnglingMod.id("sea_slug_color"), AnglingMod.id("ivory")
        )
        .attribute(RegistryAttribute.SYNCED)
        .buildAndRegister();
    public static final EntityDataSerializer<SeaSlugColor> TRACKED_DATA_HANDLER = EntityDataSerializer.forValueType(ByteBufCodecs.registry(REGISTRY.key()));

    public String getTranslationKey() {
        return "sea_slug_color." + this.getId().getNamespace() + "." + this.getId().getPath();
    }

    public Identifier getId() {
        return REGISTRY.getKey(this);
    }

    public static SeaSlugColor fromId(String id) {
        return fromId(Identifier.tryParse(id));
    }

    public static SeaSlugColor fromId(Identifier id) {
        return REGISTRY.getValue(id);
    }

    private static SeaSlugColor create(String name, int color) {
        SeaSlugColor seaSlugColor = new SeaSlugColor(color);
        COLORS.put(seaSlugColor, AnglingMod.id(name));
        return seaSlugColor;
    }

    public static void init() {
        FabricEntityDataRegistry.register(AnglingMod.id("sea_slug_color"), TRACKED_DATA_HANDLER);
        COLORS.keySet().forEach(color -> Registry.register(REGISTRY, COLORS.get(color), color));
    }

    public static class Tag {
        public static final TagKey<SeaSlugColor> BASE_COLORS = of("base_colors");
        public static final TagKey<SeaSlugColor> PATTERN_COLORS = of("pattern_colors");

        private static TagKey<SeaSlugColor> of(String id) {
            return of(AnglingMod.id(id));
        }

        public static TagKey<SeaSlugColor> of(Identifier id) {
            return TagKey.create(SeaSlugColor.REGISTRY.key(), id);
        }
    }
}
