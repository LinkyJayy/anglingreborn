package com.eightsidedsquare.angling.client.model;

import com.eightsidedsquare.angling.common.entity.CrabEntity;
import com.geckolib.constant.DataTickets;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

public class CrabEntityModel extends BasicEntityModel<CrabEntity> {
    public CrabEntityModel() {
        super("crab", false);
    }

    @Override
    protected Identifier getVariantTexture(CrabEntity entity) {
        return entity.getVariant().texture();
    }

    @Override
    public void addAdditionalStateData(CrabEntity entity, @Nullable Object relatedObject, GeoRenderState renderState) {
        super.addAdditionalStateData(entity, relatedObject, renderState);
        renderState.addGeckolibData(AnglingDataTickets.IS_BABY, entity.isBaby());
    }

    @Override
    public void poseBones(GeoRenderState renderState, BoneSnapshots bones) {
        super.poseBones(renderState, bones);
        bones.ifPresent("eyes", bone -> bone.setRotX(-renderState.getOrDefaultGeckolibData(DataTickets.ENTITY_PITCH, 0.0F) * Mth.DEG_TO_RAD));
        if (renderState.getOrDefaultGeckolibData(AnglingDataTickets.IS_BABY, false)) {
            bones.ifPresent("root", bone -> bone.setScale(0.35F, 0.35F, 0.35F).setTranslateY(-1.75F));
        }
    }
}
