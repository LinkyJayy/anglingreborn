package com.eightsidedsquare.angling.client.renderer;

import com.eightsidedsquare.angling.common.entity.UrchinBlockEntity;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.PerBoneRender;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import org.jspecify.annotations.Nullable;

public class UrchinBlockEntityRenderer<R extends BlockEntityRenderState> extends BasicBlockEntityRenderer<UrchinBlockEntity, R> {
    public UrchinBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context, "urchin");
        this.withRenderLayer(new HatLayer<>(this, context.itemModelResolver()));
    }

    private static class HatLayer<R extends BlockEntityRenderState> extends GeoRenderLayer<UrchinBlockEntity, Void, R> {
        private static final DataTicket<ItemStackRenderState> HAT = DataTicket.create("angling_urchin_hat", ItemStackRenderState.class);
        private final ItemModelResolver itemModelResolver;

        private HatLayer(GeoRenderer<UrchinBlockEntity, Void, R> renderer, ItemModelResolver itemModelResolver) {
            super(renderer);
            this.itemModelResolver = itemModelResolver;
        }

        @Override
        public void addRenderData(UrchinBlockEntity urchin, @Nullable Void relatedObject, R renderState, float partialTick) {
            if (!urchin.getHat().isEmpty()) {
                ItemStackRenderState hat = new ItemStackRenderState();
                this.itemModelResolver.updateForTopItem(hat, urchin.getHat(), ItemDisplayContext.FIXED, urchin.getLevel(), null, 0);
                renderState.addGeckolibData(HAT, hat);
            }
        }

        @Override
        public void addPerBoneRender(RenderPassInfo<R> info, BiConsumer<GeoBone, PerBoneRender<R>> consumer) {
            ItemStackRenderState hat = info.getOrDefaultGeckolibData(HAT, null);
            if (hat != null) {
                info.model().getBone("root").ifPresent(bone -> consumer.accept(bone, (renderInfo, root, renderTasks) -> {
                    PoseStack poseStack = renderInfo.poseStack();
                    root.translateAwayFromPivotPoint(poseStack);
                    poseStack.translate(0.0F, 0.625F, 0.0F);
                    poseStack.scale(0.5F, 0.5F, 0.5F);
                    hat.submit(poseStack, renderTasks, renderInfo.packedLight(), OverlayTexture.NO_OVERLAY, 0);
                }));
            }
        }
    }
}
