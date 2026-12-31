package com.eightsidedsquare.angling.client.renderer;

import com.eightsidedsquare.angling.client.model.BasicBlockEntityModel;
import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.renderer.GeoBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;

public class BasicBlockEntityRenderer<T extends BlockEntity & GeoBlockEntity, R extends BlockEntityRenderState> extends GeoBlockRenderer<T, R> {
    public BasicBlockEntityRenderer(BlockEntityRendererProvider.Context context, String name) {
        super(context, new BasicBlockEntityModel<>(name));
    }

    @Override
    public RenderType getRenderType(R renderState, Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }
}
