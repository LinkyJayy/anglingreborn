package com.eightsidedsquare.angling.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.ARGB;

public class RainbowColor {
    /** A color that cycles over time. */
    public static int get() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player == null ? -1 : ARGB.opaque(java.awt.Color.HSBtoRGB(player.tickCount / 256.0F, 0.75F, 1.0F));
    }
}
