package com.eightsidedsquare.angling.client.renderer;

import com.eightsidedsquare.angling.client.model.BasicEntityModel;
import com.eightsidedsquare.angling.common.entity.PelicanEntity;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.PerBoneRender;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

public class PelicanEntityRenderer<R extends LivingEntityRenderState> extends BasicEntityRenderer<PelicanEntity, R> {
    public PelicanEntityRenderer(EntityRendererProvider.Context context) {
        super(context, new BasicEntityModel<>("pelican", false, "head_joint"));
        this.withRenderLayer(new EntityInBeakLayer<>(this, context.getEntityRenderDispatcher()));
        this.shadowRadius = 0.35F;
    }

    private static class EntityInBeakLayer<R extends LivingEntityRenderState> extends GeoRenderLayer<PelicanEntity, Void, R> {
        private static final DataTicket<EntityRenderState> ENTITY_IN_BEAK = DataTicket.create("angling_entity_in_beak", EntityRenderState.class);
        private final EntityRenderDispatcher dispatcher;

        private EntityInBeakLayer(GeoRenderer<PelicanEntity, Void, R> renderer, EntityRenderDispatcher dispatcher) {
            super(renderer);
            this.dispatcher = dispatcher;
        }

        @Override
        public void addRenderData(PelicanEntity pelican, @Nullable Void relatedObject, R renderState, float partialTick) {
            Entity entity = pelican.isBeakOpen() ? pelican.getDisplayedEntityInBeak() : null;
            if (entity != null) {
                EntityRenderState entityState = this.dispatcher.extractEntity(entity, 0.0F);
                entityState.lightCoords = this.dispatcher.getPackedLightCoords(pelican, partialTick);
                entityState.shadowPieces.clear();
                renderState.addGeckolibData(ENTITY_IN_BEAK, entityState);
            }
        }

        @Override
        public void addPerBoneRender(RenderPassInfo<R> info, BiConsumer<GeoBone, PerBoneRender<R>> consumer) {
            EntityRenderState entityState = info.getOrDefaultGeckolibData(ENTITY_IN_BEAK, null);
            if (entityState != null && info.willRender()) {
                info.model().getBone("beak_bottom").ifPresent(bone -> consumer.accept(bone, (renderInfo, beak, renderTasks) -> {
                    PoseStack poseStack = renderInfo.poseStack();
                    beak.translateAwayFromPivotPoint(poseStack);
                    poseStack.translate(0.0F, 0.75F, -1.35F);
                    poseStack.scale(0.5F, 0.5F, 0.5F);
                    poseStack.rotateDegrees(Axis.YP, 180.0F);
                    this.dispatcher.submit(entityState, renderInfo.cameraState(), 0.0, 0.0, 0.0, poseStack, renderTasks);
                }));
            }
        }
    }
}
