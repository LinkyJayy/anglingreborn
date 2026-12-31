package com.eightsidedsquare.angling.core;

import com.eightsidedsquare.angling.common.item.RoeBlockItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;

/** The vanilla tabs the mod used in 1.19.2 were split up, so items go next to their closest vanilla counterparts. */
public class AnglingCreativeTabs {
    public static void init() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(output -> {
            output.accept(AnglingItems.FRY_SPAWN_EGG);
            output.accept(AnglingItems.SUNFISH_SPAWN_EGG);
            output.accept(AnglingItems.PELICAN_SPAWN_EGG);
            output.accept(AnglingItems.NAUTILUS_SPAWN_EGG);
            output.accept(AnglingItems.SEA_SLUG_SPAWN_EGG);
            output.accept(AnglingItems.CRAB_SPAWN_EGG);
            output.accept(AnglingItems.DONGFISH_SPAWN_EGG);
            output.accept(AnglingItems.CATFISH_SPAWN_EGG);
            output.accept(AnglingItems.SEAHORSE_SPAWN_EGG);
            output.accept(AnglingItems.BUBBLE_EYE_SPAWN_EGG);
            output.accept(AnglingItems.ANOMALOCARIS_SPAWN_EGG);
            output.accept(AnglingItems.ANGLERFISH_SPAWN_EGG);
            output.accept(AnglingItems.MAHI_MAHI_SPAWN_EGG);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
            .register(
                output -> output.insertAfter(
                        Items.TADPOLE_BUCKET,
                        AnglingItems.SUNFISH_BUCKET,
                        AnglingItems.NAUTILUS_BUCKET,
                        AnglingItems.FRY_BUCKET,
                        AnglingItems.SEA_SLUG_BUCKET,
                        AnglingItems.CRAB_BUCKET,
                        AnglingItems.DONGFISH_BUCKET,
                        AnglingItems.CATFISH_BUCKET,
                        AnglingItems.SEAHORSE_BUCKET,
                        AnglingItems.BUBBLE_EYE_BUCKET,
                        AnglingItems.ANOMALOCARIS_BUCKET,
                        AnglingItems.ANGLERFISH_BUCKET,
                        AnglingItems.MAHI_MAHI_BUCKET,
                        AnglingItems.URCHIN_BUCKET
                    )
            );
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
            .register(output -> output.insertAfter(Items.COOKED_COD, AnglingItems.SUNFISH, AnglingItems.FRIED_SUNFISH));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output -> output.accept(AnglingItems.WORM));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS)
            .register(
                output -> {
                    output.insertAfter(Items.MUD, AnglingItems.WORMY_DIRT, AnglingItems.WORMY_MUD);
                    output.insertAfter(
                        Items.SEA_PICKLE,
                        AnglingItems.DUCKWEED,
                        AnglingItems.SARGASSUM,
                        AnglingItems.ALGAE,
                        AnglingItems.PAPYRUS,
                        AnglingItems.OYSTERS,
                        AnglingItems.CLAM,
                        AnglingItems.STARFISH,
                        AnglingItems.DEAD_STARFISH,
                        AnglingItems.ANEMONE,
                        AnglingItems.SEA_SLUG_EGGS
                    );
                    output.insertAfter(Items.FROGSPAWN, RoeBlockItem.getCreativeStacks());
                }
            );
    }
}
