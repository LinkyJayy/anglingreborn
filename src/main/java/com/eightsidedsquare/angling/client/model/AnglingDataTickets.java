package com.eightsidedsquare.angling.client.model;

import com.geckolib.constant.dataticket.DataTicket;
import net.minecraft.resources.Identifier;

/** Entity data that is captured each frame for the models and renderers. */
public class AnglingDataTickets {
    public static final DataTicket<Boolean> IN_WATER = DataTicket.create("angling_in_water", Boolean.class);
    public static final DataTicket<Boolean> IS_BABY = DataTicket.create("angling_is_baby", Boolean.class);
    public static final DataTicket<Boolean> HAS_HORNGUS = DataTicket.create("angling_has_horngus", Boolean.class);
    public static final DataTicket<Identifier> TEXTURE = DataTicket.create("angling_texture", Identifier.class);
}
