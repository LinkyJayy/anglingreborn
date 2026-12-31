package com.eightsidedsquare.angling.client.renderer;

import com.eightsidedsquare.angling.client.model.BasicEntityModel;
import com.eightsidedsquare.angling.common.entity.SeaSlugEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.Nullable;

public class SeaSlugEntityRenderer<R extends LivingEntityRenderState> extends BasicEntityRenderer<SeaSlugEntity, R> {
    public SeaSlugEntityRenderer(EntityRendererProvider.Context context) {
        super(context, new BasicEntityModel<>("sea_slug", false));
        this.withRenderLayer(new TintedTextureLayer<>(this, entity -> {
            Identifier texture = entity.getPattern().texture();
            return texture == null ? null : new TintedTextureLayer.Pass(texture, entity.getPatternColor().color(), entity.isBioluminescent());
        }));
        this.shadowRadius = 0.1F;
    }

    @Override
    public int getRenderColor(SeaSlugEntity entity, @Nullable Void relatedObject, float partialTick) {
        return ARGB.multiply(super.getRenderColor(entity, relatedObject, partialTick), ARGB.opaque(entity.getBaseColor().color()));
    }
}
