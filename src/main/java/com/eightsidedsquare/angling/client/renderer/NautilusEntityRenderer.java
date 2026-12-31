package com.eightsidedsquare.angling.client.renderer;

import com.eightsidedsquare.angling.client.model.NautilusEntityModel;
import com.eightsidedsquare.angling.common.entity.NautilusEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class NautilusEntityRenderer<R extends LivingEntityRenderState> extends BasicEntityRenderer<NautilusEntity, R> {
    public NautilusEntityRenderer(EntityRendererProvider.Context context) {
        super(context, new NautilusEntityModel());
        this.withScale(0.65F);
    }
}
