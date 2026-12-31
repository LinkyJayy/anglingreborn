package com.eightsidedsquare.angling.common.entity.util;

import com.eightsidedsquare.angling.core.AnglingEntities;
import com.eightsidedsquare.angling.core.AnglingUtil;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.level.Level;

public abstract class FishVariantInheritance {
    private static final Map<EntityType<? extends AbstractFish>, FishVariantInheritance> INHERITANCE_TYPES = new HashMap<>();
    public static final FishVariantInheritance SIMPLE_INHERITANCE = new FishVariantInheritance() {
        @Override
        protected CompoundTag getChild(CompoundTag parent, CompoundTag mate, CompoundTag child, Level world) {
            return child;
        }
    };

    public static void init() {
        registerVariantInheritance(EntityTypes.COD, SIMPLE_INHERITANCE);
        registerVariantInheritance(EntityTypes.SALMON, SIMPLE_INHERITANCE);
        registerVariantInheritance(EntityTypes.PUFFERFISH, SIMPLE_INHERITANCE);
        registerVariantInheritance(AnglingEntities.DONGFISH, SIMPLE_INHERITANCE);
        registerVariantInheritance(
            EntityTypes.TROPICAL_FISH,
            new FishVariantInheritance() {
                @Override
                protected CompoundTag getChild(CompoundTag parent, CompoundTag mate, CompoundTag child, Level world) {
                    int parentVariant = parent.getIntOr("Variant", 0);
                    int mateVariant = mate.getIntOr("Variant", 0);
                    RandomSource random = world.getRandom();
                    int variant = this.pickRandomTropicalFishVariantValue(parentVariant, mateVariant, random, 0, 65535, false)
                        | this.pickRandomTropicalFishVariantValue(parentVariant, mateVariant, random, 16, 255, true)
                        | this.pickRandomTropicalFishVariantValue(parentVariant, mateVariant, random, 24, 255, true);
                    child.putInt("Variant", variant);
                    return child;
                }

                private int pickRandomTropicalFishVariantValue(int parentVariant, int mateVariant, RandomSource random, int shift, int size, boolean color) {
                    return random.nextInt(16) == 0
                        ? (color ? random.nextInt(15) : random.nextInt(2) | random.nextInt(6) << 8) << shift
                        : ((random.nextBoolean() ? parentVariant : mateVariant) >> shift & size) << shift;
                }
            }
        );
        registerVariantInheritance(AnglingEntities.SUNFISH, new FishVariantInheritance() {
            @Override
            protected CompoundTag getChild(CompoundTag parent, CompoundTag mate, CompoundTag child, Level world) {
                SunfishVariant parentVariant = SunfishVariant.fromId(Identifier.tryParse(parent.getStringOr("Variant", "")));
                SunfishVariant mateVariant = SunfishVariant.fromId(Identifier.tryParse(mate.getStringOr("Variant", "")));
                SunfishVariant childVariant = world.getRandom().nextBoolean() ? parentVariant : mateVariant;
                if (AnglingUtil.pairsAreEqual(parentVariant, mateVariant, SunfishVariant.BLUEGILL, SunfishVariant.REDBREAST)) {
                    childVariant = SunfishVariant.BLUEGILL_AND_REDBREAST_HYBRID;
                } else if (AnglingUtil.pairsAreEqual(parentVariant, mateVariant, SunfishVariant.BLUEGILL, SunfishVariant.PUMPKINSEED)) {
                    childVariant = SunfishVariant.BLUEGILL_AND_PUMPKINSEED_HYBRID;
                } else if (childVariant.equals(SunfishVariant.DIANSUS_DIANSUR)) {
                    childVariant = SunfishVariant.GREEN;
                }

                child.putString("Variant", SunfishVariant.getId(childVariant).toString());
                return child;
            }
        });
    }

    public static FishVariantInheritance getVariantInheritance(EntityType<?> entityType) {
        return INHERITANCE_TYPES.getOrDefault(entityType, SIMPLE_INHERITANCE);
    }

    public static <U extends AbstractFish> void registerVariantInheritance(EntityType<U> type, FishVariantInheritance variantBreeder) {
        INHERITANCE_TYPES.put(type, variantBreeder);
    }

    protected abstract CompoundTag getChild(CompoundTag var1, CompoundTag var2, CompoundTag var3, Level var4);

    public CompoundTag getChild(CompoundTag parent, CompoundTag mate, Level world) {
        CompoundTag child = new CompoundTag();
        return this.getChild(parent, mate, child, world);
    }
}
