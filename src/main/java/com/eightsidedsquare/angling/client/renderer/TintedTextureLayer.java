package com.eightsidedsquare.angling.client.renderer;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Function;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/** Renders the model again with another texture, which can have its own color and glow in the dark. */
public class TintedTextureLayer<T extends LivingEntity & GeoEntity, R extends LivingEntityRenderState> extends GeoRenderLayer<T, Void, R> {
    private static final DataTicket<Pass> PASS = DataTicket.create("angling_tinted_texture", Pass.class);
    private final Function<T, Pass> passFactory;

    public TintedTextureLayer(GeoRenderer<T, Void, R> renderer, Function<T, @Nullable Pass> passFactory) {
        super(renderer);
        this.passFactory = passFactory;
    }

    @Override
    public void addRenderData(T entity, @Nullable Void relatedObject, R renderState, float partialTick) {
        Pass pass = this.passFactory.apply(entity);
        if (pass != null) {
            renderState.addGeckolibData(PASS, pass);
        }
    }

    @Override
    public void submitRenderTask(RenderPassInfo<R> info, SubmitNodeCollector renderTasks) {
        Pass pass = info.getOrDefaultGeckolibData(PASS, null);
        if (pass == null || !info.willRender() || info.renderState().isInvisible) {
            return;
        }

        int light = pass.glowing() ? LightCoordsUtil.FULL_BRIGHT : info.packedLight();
        int color = ARGB.opaque(pass.color());
        renderTasks.order(1).submitCustomGeometry(info.poseStack(), RenderTypes.entityTranslucent(pass.texture()), (pose, vertexConsumer) -> {
            PoseStack poseStack = info.poseStack();
            poseStack.pushPose();
            poseStack.last().set(pose);
            info.renderPosed(() -> info.model().render(info, vertexConsumer, light, info.packedOverlay(), color));
            poseStack.popPose();
        });
    }

    public record Pass(Identifier texture, int color, boolean glowing) {
    }
}
