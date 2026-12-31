package com.eightsidedsquare.angling.core.ai;

import com.eightsidedsquare.angling.common.entity.ai.PelicanAttackablesSensor;
import com.eightsidedsquare.angling.core.AnglingMod;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;

public class AnglingSensorTypes {
    public static final SensorType<PelicanAttackablesSensor> PELICAN_ATTACKABLES = register("pelican_attackables", PelicanAttackablesSensor::new);

    private static <U extends Sensor<?>> SensorType<U> register(String name, Supplier<U> factory) {
        return Registry.register(BuiltInRegistries.SENSOR_TYPE, AnglingMod.id(name), new SensorType<>(factory));
    }

    public static void init() {
    }
}
