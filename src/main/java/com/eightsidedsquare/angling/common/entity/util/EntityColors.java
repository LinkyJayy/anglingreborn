package com.eightsidedsquare.angling.common.entity.util;

import com.eightsidedsquare.angling.core.AnglingEntities;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.DyeColor;

/**
 * Representative colors of the fish that can lay roe. These used to be read from the spawn eggs, which no longer carry
 * color information.
 */
public class EntityColors {
    public static final int DEFAULT_COLOR = 0xFFFFFF;
    private static final Map<EntityType<?>, Integer> COLORS = new HashMap<>();

    public static void init() {
        register(EntityTypes.COD, 0xC1A76A);
        register(EntityTypes.SALMON, 0xA00F10);
        register(EntityTypes.PUFFERFISH, 0xF6B201);
        register(EntityTypes.TROPICAL_FISH, 0xEF6915);
        register(EntityTypes.TADPOLE, 0x6D533D);
        register(AnglingEntities.FRY, 16777215);
        register(AnglingEntities.SUNFISH, 7697460);
        register(AnglingEntities.NAUTILUS, 13946051);
        register(AnglingEntities.DONGFISH, 10444896);
        register(AnglingEntities.CATFISH, 2894391);
        register(AnglingEntities.SEAHORSE, 14927190);
        register(AnglingEntities.BUBBLE_EYE, 12734238);
        register(AnglingEntities.ANOMALOCARIS, 15447445);
        register(AnglingEntities.ANGLERFISH, 5776668);
        register(AnglingEntities.MAHI_MAHI, 11712297);
    }

    /** Lets other mods give their fish a roe color when adding them to {@code #angling:spawning_fish}. */
    public static void register(EntityType<?> type, int color) {
        COLORS.put(type, color);
    }

    public static int get(EntityType<?> type) {
        return COLORS.getOrDefault(type, DEFAULT_COLOR);
    }

    /** The color that tropical fish pass on to their roe. */
    public static int get(DyeColor color) {
        return switch (color) {
            case WHITE -> 0xFFFFFF;
            case ORANGE -> 0xFF681F;
            case MAGENTA -> 0xFF00FF;
            case LIGHT_BLUE -> 0x9AC0CD;
            case YELLOW -> 0xFFFF00;
            case LIME -> 0xBFFF00;
            case PINK -> 0xFF69B4;
            case GRAY -> 0x808080;
            case LIGHT_GRAY -> 0xD3D3D3;
            case CYAN -> 0x00FFFF;
            case PURPLE -> 0xA020F0;
            case BLUE -> 0x0000FF;
            case BROWN -> 0x8B4513;
            case GREEN -> 0x00FF00;
            case RED -> 0xFF0000;
            case BLACK -> 0x000000;
        };
    }
}
