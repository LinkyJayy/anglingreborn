package com.eightsidedsquare.angling.core;

import com.eightsidedsquare.angling.common.item.AnglingMobBucketItem;
import com.eightsidedsquare.angling.common.item.RoeBlockItem;
import com.eightsidedsquare.angling.common.item.UrchinBucketItem;
import com.eightsidedsquare.angling.common.item.WormItem;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PlaceOnFluidBlockItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public class AnglingItems {
    /** A 20% chance per item, which vanilla has no equivalent for. */
    private static final ResourceKey<ContextIntProvider> COMPOSTABLE_VERY_LOW = ResourceKey.create(
        Registries.CONTEXT_INT_PROVIDER, AnglingMod.id("compostable/very_low")
    );

    public static final Item FRY_SPAWN_EGG = createSpawnEgg("fry", AnglingEntities.FRY);
    public static final Item SUNFISH_SPAWN_EGG = createSpawnEgg("sunfish", AnglingEntities.SUNFISH);
    public static final Item PELICAN_SPAWN_EGG = createSpawnEgg("pelican", AnglingEntities.PELICAN);
    public static final Item NAUTILUS_SPAWN_EGG = createSpawnEgg("nautilus", AnglingEntities.NAUTILUS);
    public static final Item SEA_SLUG_SPAWN_EGG = createSpawnEgg("sea_slug", AnglingEntities.SEA_SLUG);
    public static final Item CRAB_SPAWN_EGG = createSpawnEgg("crab", AnglingEntities.CRAB);
    public static final Item DONGFISH_SPAWN_EGG = createSpawnEgg("dongfish", AnglingEntities.DONGFISH);
    public static final Item CATFISH_SPAWN_EGG = createSpawnEgg("catfish", AnglingEntities.CATFISH);
    public static final Item SEAHORSE_SPAWN_EGG = createSpawnEgg("seahorse", AnglingEntities.SEAHORSE);
    public static final Item BUBBLE_EYE_SPAWN_EGG = createSpawnEgg("bubble_eye", AnglingEntities.BUBBLE_EYE);
    public static final Item ANOMALOCARIS_SPAWN_EGG = createSpawnEgg("anomalocaris", AnglingEntities.ANOMALOCARIS);
    public static final Item ANGLERFISH_SPAWN_EGG = createSpawnEgg("anglerfish", AnglingEntities.ANGLERFISH);
    public static final Item MAHI_MAHI_SPAWN_EGG = createSpawnEgg("mahi_mahi", AnglingEntities.MAHI_MAHI);

    public static final Item ROE = createBlockItem("roe", settings -> new RoeBlockItem(AnglingBlocks.ROE, settings), new Item.Properties().stacksTo(1));
    public static final Item SEA_SLUG_EGGS = createBlockItem("sea_slug_eggs", AnglingBlocks.SEA_SLUG_EGGS, new Item.Properties().stacksTo(1));
    public static final Item DUCKWEED = createBlockItem(
        "duckweed",
        settings -> new PlaceOnFluidBlockItem(AnglingBlocks.DUCKWEED, settings),
        new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW)
    );
    public static final Item SARGASSUM = createBlockItem(
        "sargassum",
        settings -> new PlaceOnFluidBlockItem(AnglingBlocks.SARGASSUM, settings),
        new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW)
    );
    public static final Item ALGAE = createBlockItem("algae", AnglingBlocks.ALGAE, new Item.Properties().compostable(COMPOSTABLE_VERY_LOW));
    public static final Item WORMY_DIRT = createBlockItem("wormy_dirt", AnglingBlocks.WORMY_DIRT, new Item.Properties());
    public static final Item WORMY_MUD = createBlockItem("wormy_mud", AnglingBlocks.WORMY_MUD, new Item.Properties());
    public static final Item OYSTERS = createBlockItem("oysters", AnglingBlocks.OYSTERS, new Item.Properties());
    public static final Item STARFISH = createBlockItem("starfish", AnglingBlocks.STARFISH, new Item.Properties());
    public static final Item DEAD_STARFISH = createBlockItem("dead_starfish", AnglingBlocks.DEAD_STARFISH, new Item.Properties());
    public static final Item CLAM = createBlockItem("clam", AnglingBlocks.CLAM, new Item.Properties());
    public static final Item ANEMONE = createBlockItem("anemone", AnglingBlocks.ANEMONE, new Item.Properties());
    public static final Item PAPYRUS = createBlockItem("papyrus", AnglingBlocks.PAPYRUS, new Item.Properties().compostable(COMPOSTABLE_VERY_LOW));

    public static final Item SUNFISH_BUCKET = createBucket("sunfish", AnglingEntities.SUNFISH);
    public static final Item NAUTILUS_BUCKET = createBucket("nautilus", AnglingEntities.NAUTILUS);
    public static final Item FRY_BUCKET = createBucket("fry", AnglingEntities.FRY);
    public static final Item SEA_SLUG_BUCKET = createBucket("sea_slug", AnglingEntities.SEA_SLUG);
    public static final Item CRAB_BUCKET = createBucket("crab", AnglingEntities.CRAB);
    public static final Item DONGFISH_BUCKET = createBucket("dongfish", AnglingEntities.DONGFISH);
    public static final Item CATFISH_BUCKET = createBucket("catfish", AnglingEntities.CATFISH);
    public static final Item SEAHORSE_BUCKET = createBucket("seahorse", AnglingEntities.SEAHORSE);
    public static final Item BUBBLE_EYE_BUCKET = createBucket("bubble_eye", AnglingEntities.BUBBLE_EYE);
    public static final Item ANOMALOCARIS_BUCKET = createBucket("anomalocaris", AnglingEntities.ANOMALOCARIS);
    public static final Item ANGLERFISH_BUCKET = createBucket("anglerfish", AnglingEntities.ANGLERFISH);
    public static final Item MAHI_MAHI_BUCKET = createBucket("mahi_mahi", AnglingEntities.MAHI_MAHI);
    public static final Item URCHIN_BUCKET = create("urchin_bucket", UrchinBucketItem::new, new Item.Properties().stacksTo(1));
    public static final Item WORM = create("worm", WormItem::new, new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE));
    public static final Item SUNFISH = create(
        "sunfish", Item::new, new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).build())
    );
    public static final Item FRIED_SUNFISH = create(
        "fried_sunfish", Item::new, new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.9F).build())
    );

    public static void init() {
    }

    private static Item create(String name, Function<Item.Properties, Item> factory, Item.Properties settings) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, AnglingMod.id(name));
        Item item = factory.apply(settings.setId(key));
        if (item instanceof BlockItem blockItem) {
            blockItem.registerBlocks(Item.BY_BLOCK, item);
        }

        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    private static Item createBlockItem(String name, Function<Item.Properties, Item> factory, Item.Properties settings) {
        return create(name, factory, settings.useBlockDescriptionPrefix());
    }

    private static Item createBlockItem(String name, Block block, Item.Properties settings) {
        return createBlockItem(name, properties -> new BlockItem(block, properties), settings);
    }

    private static Item createBucket(String name, EntityType<? extends Mob> type) {
        return create(
            name + "_bucket",
            settings -> new AnglingMobBucketItem(type, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, settings),
            new Item.Properties()
                .stacksTo(1)
                .component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
                .dispensed(DispenseBehaviorIds.FILLED_BUCKET)
        );
    }

    private static Item createSpawnEgg(String name, EntityType<? extends Mob> type) {
        return create(name + "_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(type).dispensed(DispenseBehaviorIds.SPAWN_EGG));
    }
}
