package com.eightsidedsquare.angling.client.model;

import com.eightsidedsquare.angling.common.entity.SunfishEntity;
import net.minecraft.resources.Identifier;

public class SunfishEntityModel extends BasicEntityModel<SunfishEntity> {
    public SunfishEntityModel() {
        super("sunfish", true);
    }

    @Override
    protected Identifier getVariantTexture(SunfishEntity entity) {
        return entity.getVariant().texture();
    }
}
