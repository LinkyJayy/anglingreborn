package com.eightsidedsquare.angling.client.model;

import com.eightsidedsquare.angling.common.entity.DongfishEntity;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import org.jspecify.annotations.Nullable;

public class DongfishEntityModel extends BasicEntityModel<DongfishEntity> {
    public DongfishEntityModel() {
        super("dongfish", true);
    }

    @Override
    public void addAdditionalStateData(DongfishEntity entity, @Nullable Object relatedObject, GeoRenderState renderState) {
        super.addAdditionalStateData(entity, relatedObject, renderState);
        renderState.addGeckolibData(AnglingDataTickets.HAS_HORNGUS, entity.hasHorngus());
    }

    @Override
    public void poseBones(GeoRenderState renderState, BoneSnapshots bones) {
        super.poseBones(renderState, bones);
        if (!renderState.getOrDefaultGeckolibData(AnglingDataTickets.HAS_HORNGUS, true)) {
            bones.ifPresent("scungle", bone -> bone.skipRender(true).skipChildrenRender(true));
        }
    }
}
