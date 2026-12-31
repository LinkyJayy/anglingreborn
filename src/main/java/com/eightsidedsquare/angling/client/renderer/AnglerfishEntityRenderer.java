package com.eightsidedsquare.angling.client.renderer;

import com.eightsidedsquare.angling.client.model.BasicEntityModel;
import com.eightsidedsquare.angling.common.entity.AnglerfishEntity;
import com.eightsidedsquare.angling.core.AnglingMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class AnglerfishEntityRenderer<R extends LivingEntityRenderState> extends BasicEntityRenderer<AnglerfishEntity, R> {
    private static final TintedTextureLayer.Pass OVERLAY = new TintedTextureLayer.Pass(
        AnglingMod.id("textures/entity/anglerfish/anglerfish_overlay.png"), 0xFFFFFF, true
    );

    public AnglerfishEntityRenderer(EntityRendererProvider.Context context) {
        super(context, new BasicEntityModel<>("anglerfish", true));
        this.withRenderLayer(new TintedTextureLayer<>(this, entity -> OVERLAY));
    }
}
