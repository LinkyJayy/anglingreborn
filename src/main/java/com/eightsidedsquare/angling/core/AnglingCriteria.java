package com.eightsidedsquare.angling.core;

import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class AnglingCriteria {
    public static final PlayerTrigger TRADED_WITH_PELICAN = Registry.register(
        BuiltInRegistries.TRIGGER_TYPES, AnglingMod.id("traded_with_pelican"), new PlayerTrigger()
    );

    public static void init() {
    }
}
