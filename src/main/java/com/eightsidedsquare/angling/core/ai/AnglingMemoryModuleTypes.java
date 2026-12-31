package com.eightsidedsquare.angling.core.ai;

import com.eightsidedsquare.angling.core.AnglingMod;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class AnglingMemoryModuleTypes {
    public static final MemoryModuleType<Unit> SOARING_COOLDOWN = register("soaring_cooldown", Unit.CODEC);
    public static final MemoryModuleType<Unit> CAN_TRADE = register("can_trade", Unit.CODEC);
    public static final MemoryModuleType<Unit> HAS_TRADED = register("has_traded", Unit.CODEC);

    private static <U> MemoryModuleType<U> register(String name, Codec<U> codec) {
        return Registry.register(BuiltInRegistries.MEMORY_MODULE_TYPE, AnglingMod.id(name), new MemoryModuleType<>(Optional.of(codec)));
    }

    public static void init() {
    }
}
