package com.eightsidedsquare.angling.core;

import com.eightsidedsquare.angling.common.entity.util.FishSpawningComponent;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityProcessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

public class AnglingUtil {
    private static final List<String> TRANSIENT_ENTITY_DATA = List.of(
        "AbsorptionAmount",
        "Air",
        "Brain",
        "CanPickUpLoot",
        "DeathTime",
        "FallFlying",
        "Fire",
        "FromBucket",
        "Health",
        "HurtTime",
        "Invulnerable",
        "LeftHanded",
        "Motion",
        "OnGround",
        "PersistenceRequired",
        "PortalCooldown",
        "Pos",
        "Rotation",
        "UUID",
        "attributes",
        "current_explosion_impact_pos",
        "current_impulse_context_reset_grace_time",
        "drop_chances",
        "equipment",
        "fall_distance",
        "home_pos",
        "home_radius",
        "invulnerable_time",
        "last_hurt_by_player_memory_time",
        "ticks_since_last_hurt_by_mob",
        FishSpawningComponent.KEY
    );

    public static <T> List<T> getTagValues(Level world, TagKey<T> tagKey) {
        return world.registryAccess()
            .lookupOrThrow(tagKey.registry())
            .get(tagKey)
            .map(entries -> entries.stream().map(Holder::value).toList())
            .orElse(List.of());
    }

    public static <T> T getRandomTagValue(Level world, TagKey<T> tagKey, RandomSource random) {
        return Util.getRandom(getTagValues(world, tagKey), random);
    }

    public static CompoundTag entityToNbt(Entity entity, boolean stripData) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        entity.saveWithoutId(output);
        CompoundTag nbt = output.buildResult();
        nbt.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());
        if (stripData) {
            TRANSIENT_ENTITY_DATA.forEach(nbt::remove);
        }

        return nbt;
    }

    public static void loadEntityData(Entity entity, CompoundTag nbt) {
        entity.load(TagValueInput.create(ProblemReporter.DISCARDING, entity.registryAccess(), nbt));
    }

    public static Optional<Entity> entityFromNbt(CompoundTag nbt, Level world) {
        if (nbt.getString("id").isEmpty()) {
            return Optional.empty();
        }

        return Optional.ofNullable(EntityType.loadEntityRecursive(nbt.copy(), world, new EntitySpawnRequest(EntitySpawnReason.LOAD, false), EntityProcessor.NOP));
    }

    /** Creates the save data of the mob held in a bucket, or nothing if the item is not a mob bucket. */
    public static Optional<CompoundTag> getBucketedEntityNbt(ItemStack stack, ServerLevel world) {
        if (!(stack.getItem() instanceof MobBucketItem bucketItem)) {
            return Optional.empty();
        }

        Mob mob = bucketItem.type.create(world, EntitySpawnReason.BUCKET);
        if (mob == null) {
            return Optional.empty();
        }

        mob.applyComponentsFromItemStack(stack);
        if (mob instanceof Bucketable bucketable) {
            bucketable.loadFromBucketTag(stack.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY).copyTag());
        }

        return Optional.of(entityToNbt(mob, true));
    }

    public static <A, B, C, D> boolean pairsAreEqual(A a1, B a2, C b1, D b2) {
        return a1.equals(b1) && a2.equals(b2) || a1.equals(b2) && a2.equals(b1);
    }
}
