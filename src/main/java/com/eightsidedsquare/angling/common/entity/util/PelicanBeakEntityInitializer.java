package com.eightsidedsquare.angling.common.entity.util;

import com.eightsidedsquare.angling.core.AnglingEntities;
import com.eightsidedsquare.angling.core.AnglingUtil;
import com.eightsidedsquare.angling.core.tags.AnglingEntityTypeTags;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.level.Level;

public abstract class PelicanBeakEntityInitializer {
    private static final Map<EntityType<?>, PelicanBeakEntityInitializer> INITIALIZERS = new HashMap<>();
    public static final PelicanBeakEntityInitializer SIMPLE_INITIALIZER = new PelicanBeakEntityInitializer() {
        @Override
        public CompoundTag initialize(CompoundTag nbt, RandomSource random, Level world) {
            return nbt;
        }
    };

    public abstract CompoundTag initialize(CompoundTag var1, RandomSource var2, Level var3);

    public static void init() {
        registerInitializer(AnglingEntities.DONGFISH, new PelicanBeakEntityInitializer() {
            @Override
            public CompoundTag initialize(CompoundTag nbt, RandomSource random, Level world) {
                nbt.putBoolean("HasHorngus", true);
                return nbt;
            }
        });
        registerInitializer(EntityTypes.PUFFERFISH, new PelicanBeakEntityInitializer() {
            @Override
            public CompoundTag initialize(CompoundTag nbt, RandomSource random, Level world) {
                nbt.putInt("PuffState", random.nextInt(3));
                return nbt;
            }
        });
        registerInitializer(
            EntityTypes.TROPICAL_FISH,
            new PelicanBeakEntityInitializer() {
                @Override
                public CompoundTag initialize(CompoundTag nbt, RandomSource random, Level world) {
                    int variant = random.nextInt(5) == 0
                        ? random.nextInt(2) | random.nextInt(6) << 8 | random.nextInt(15) << 16 | random.nextInt(15) << 24
                        : Util.getRandom(TropicalFish.COMMON_VARIANTS, random).getPackedId();
                    nbt.putInt("Variant", variant);
                    return nbt;
                }
            }
        );
        registerInitializer(EntityTypes.AXOLOTL, new PelicanBeakEntityInitializer() {
            @Override
            public CompoundTag initialize(CompoundTag nbt, RandomSource random, Level world) {
                nbt.putInt("Variant", Axolotl.Variant.getCommonSpawnVariant(random).getId());
                return nbt;
            }
        });
        registerInitializer(
            EntityTypes.FROG,
            new PelicanBeakEntityInitializer() {
                @Override
                public CompoundTag initialize(CompoundTag nbt, RandomSource random, Level world) {
                    world.registryAccess()
                        .lookupOrThrow(Registries.FROG_VARIANT)
                        .getRandom(random)
                        .ifPresent(variant -> nbt.putString("variant", variant.key().identifier().toString()));

                    return nbt;
                }
            }
        );
        registerInitializer(EntityTypes.RABBIT, new PelicanBeakEntityInitializer() {
            @Override
            public CompoundTag initialize(CompoundTag nbt, RandomSource random, Level world) {
                nbt.putInt("RabbitType", random.nextInt(6));
                return nbt;
            }
        });
        registerInitializer(
            AnglingEntities.SUNFISH,
            new PelicanBeakEntityInitializer() {
                @Override
                public CompoundTag initialize(CompoundTag nbt, RandomSource random, Level world) {
                    Identifier variant = SunfishVariant.REGISTRY
                        .getKey((SunfishVariant)AnglingUtil.getRandomTagValue(world, SunfishVariant.Tag.PELICAN_BEAK_VARIANTS, random));
                    if (variant != null) {
                        nbt.putString("Variant", variant.toString());
                    }

                    return nbt;
                }
            }
        );
        registerInitializer(AnglingEntities.FRY, new PelicanBeakEntityInitializer() {
            @Override
            public CompoundTag initialize(CompoundTag nbt, RandomSource random, Level world) {
                EntityType<?> growUpTo = AnglingUtil.getRandomTagValue(world, AnglingEntityTypeTags.SPAWNING_FISH, random);
                nbt.putString("GrowUpTo", BuiltInRegistries.ENTITY_TYPE.getKey(growUpTo).toString());
                CompoundTag variant = new CompoundTag();
                if (!growUpTo.equals(AnglingEntities.FRY)) {
                    getInitializer(growUpTo).initialize(variant, random, world);
                }

                nbt.put("Variant", variant);
                nbt.putInt("Age", -12000);
                nbt.putInt("Color", EntityColors.get(growUpTo));

                return nbt;
            }
        });
        registerInitializer(AnglingEntities.SEA_SLUG, new PelicanBeakEntityInitializer() {
            @Override
            public CompoundTag initialize(CompoundTag nbt, RandomSource random, Level world) {
                nbt.putString("Pattern", AnglingUtil.<SeaSlugPattern>getRandomTagValue(world, SeaSlugPattern.Tag.NATURAL_PATTERNS, random).getId().toString());
                nbt.putString("BaseColor", AnglingUtil.<SeaSlugColor>getRandomTagValue(world, SeaSlugColor.Tag.BASE_COLORS, random).getId().toString());
                nbt.putString("PatternColor", AnglingUtil.<SeaSlugColor>getRandomTagValue(world, SeaSlugColor.Tag.PATTERN_COLORS, random).getId().toString());
                nbt.putBoolean("Bioluminescent", random.nextBoolean());
                return nbt;
            }
        });
        registerInitializer(AnglingEntities.CRAB, new PelicanBeakEntityInitializer() {
            @Override
            public CompoundTag initialize(CompoundTag nbt, RandomSource random, Level world) {
                nbt.putString("Variant", AnglingUtil.<CrabVariant>getRandomTagValue(world, CrabVariant.Tag.NATURAL_VARIANTS, random).getId().toString());
                return nbt;
            }
        });
    }

    public static PelicanBeakEntityInitializer getInitializer(EntityType<?> type) {
        return INITIALIZERS.getOrDefault(type, SIMPLE_INITIALIZER);
    }

    public static void registerInitializer(EntityType<?> type, PelicanBeakEntityInitializer initializer) {
        INITIALIZERS.put(type, initializer);
    }
}
