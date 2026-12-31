package com.eightsidedsquare.angling.core;

import com.eightsidedsquare.angling.common.entity.util.CrabVariant;
import com.eightsidedsquare.angling.common.entity.util.EntityColors;
import com.eightsidedsquare.angling.common.entity.util.FishVariantInheritance;
import com.eightsidedsquare.angling.common.entity.util.PelicanBeakEntityInitializer;
import com.eightsidedsquare.angling.common.entity.util.SeaSlugColor;
import com.eightsidedsquare.angling.common.entity.util.SeaSlugPattern;
import com.eightsidedsquare.angling.common.entity.util.SunfishVariant;
import com.eightsidedsquare.angling.common.world.PelicanSpawner;
import com.eightsidedsquare.angling.core.ai.AnglingMemoryModuleTypes;
import com.eightsidedsquare.angling.core.ai.AnglingSensorTypes;
import com.eightsidedsquare.angling.core.world.AnglingFeatures;
import com.eightsidedsquare.angling.core.world.AnglingPlacedFeatures;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;

public class AnglingMod implements ModInitializer {
    public static final String MOD_ID = "angling";

    @Override
    public void onInitialize() {
        AnglingSounds.init();
        AnglingEntityDataSerializers.init();
        SunfishVariant.init();
        SeaSlugPattern.init();
        SeaSlugColor.init();
        CrabVariant.init();
        AnglingBlocks.init();
        AnglingEntities.init();
        AnglingItems.init();
        AnglingCreativeTabs.init();
        AnglingMemoryModuleTypes.init();
        AnglingSensorTypes.init();
        AnglingCriteria.init();
        AnglingFeatures.init();
        AnglingPlacedFeatures.init();
        AnglingParticles.init();
        EntityColors.init();
        FishVariantInheritance.init();
        PelicanBeakEntityInitializer.init();
        PelicanSpawner spawner = new PelicanSpawner();
        ServerTickEvents.END_LEVEL_TICK.register(spawner::tick);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
