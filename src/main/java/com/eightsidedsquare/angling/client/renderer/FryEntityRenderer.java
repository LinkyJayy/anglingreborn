package com.eightsidedsquare.angling.client.renderer;

import com.eightsidedsquare.angling.client.model.BasicEntityModel;
import com.eightsidedsquare.angling.common.entity.FryEntity;
import com.eightsidedsquare.angling.core.AnglingMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.Nullable;

/** Fry have colored innards inside of a see-through body. */
public class FryEntityRenderer<R extends LivingEntityRenderState> extends BasicEntityRenderer<FryEntity, R> {
    private static final Identifier INNARDS = AnglingMod.id("textures/entity/fry/fry_innards.png");
    private static final TintedTextureLayer.Pass BODY = new TintedTextureLayer.Pass(AnglingMod.id("textures/entity/fry/fry.png"), 0xFFFFFF, false);

    public FryEntityRenderer(EntityRendererProvider.Context context) {
        super(context, new BasicEntityModel<>("fry", true) {
            @Override
            protected Identifier getVariantTexture(FryEntity entity) {
                return INNARDS;
            }
        });
        this.withRenderLayer(new TintedTextureLayer<>(this, entity -> BODY));
    }

    @Override
    public int getRenderColor(FryEntity entity, @Nullable Void relatedObject, float partialTick) {
        return ARGB.multiply(super.getRenderColor(entity, relatedObject, partialTick), ARGB.opaque(entity.getColor()));
    }
}
