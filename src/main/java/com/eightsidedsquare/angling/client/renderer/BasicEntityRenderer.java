package com.eightsidedsquare.angling.client.renderer;

import com.eightsidedsquare.angling.client.model.BasicEntityModel;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

public class BasicEntityRenderer<T extends LivingEntity & GeoEntity, R extends LivingEntityRenderState> extends GeoEntityRenderer<T, R> {
    private final BasicEntityModel<T> entityModel;

    public BasicEntityRenderer(EntityRendererProvider.Context context, BasicEntityModel<T> model) {
        super(context, model);
        this.entityModel = model;
    }

    @Override
    @Nullable
    public RenderType getRenderType(R renderState, Identifier texture) {
        return renderState.isInvisible ? super.getRenderType(renderState, texture) : RenderTypes.entityTranslucent(texture);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> info, BoneSnapshots bones) {
        this.entityModel.poseBones(info.renderState(), bones);
    }
}
