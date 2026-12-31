package com.eightsidedsquare.angling.client.model;

import com.eightsidedsquare.angling.core.AnglingMod;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;

public class BasicBlockEntityModel<T extends BlockEntity & GeoAnimatable> extends GeoModel<T> {
    private final Identifier model;
    private final Identifier texture;

    public BasicBlockEntityModel(String name) {
        this.model = AnglingMod.id(name);
        this.texture = AnglingMod.id("textures/entity/" + name + "/" + name + ".png");
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return this.model;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return renderState.getOrDefaultGeckolibData(AnglingDataTickets.TEXTURE, this.texture);
    }

    @Override
    public Identifier getAnimationResource(T blockEntity) {
        return this.model;
    }
}
