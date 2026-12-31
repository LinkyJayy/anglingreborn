package com.eightsidedsquare.angling.client.renderer;

import com.eightsidedsquare.angling.client.model.AnglingDataTickets;
import com.eightsidedsquare.angling.common.entity.StarfishBlockEntity;
import com.eightsidedsquare.angling.core.AnglingBlocks;
import com.eightsidedsquare.angling.core.AnglingMod;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

public class StarfishBlockEntityRenderer<R extends BlockEntityRenderState> extends BasicBlockEntityRenderer<StarfishBlockEntity, R> {
    private static final Identifier DEAD_TEXTURE = AnglingMod.id("textures/entity/starfish/dead_starfish.png");
    private static final DataTicket<Vec3i> ROTATION = DataTicket.create("angling_starfish_rotation", Vec3i.class);
    private static final DataTicket<Double> RANDOM_ROTATION = DataTicket.create("angling_starfish_random_rotation", Double.class);

    public StarfishBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context, "starfish");
    }

    @Override
    public int getRenderColor(StarfishBlockEntity entity, @Nullable Void relatedObject, float partialTick) {
        if (entity.getBlockState().is(AnglingBlocks.DEAD_STARFISH)) {
            return -1;
        }

        return ARGB.opaque(entity.isRainbow() ? RainbowColor.get() : entity.getColor());
    }

    @Override
    public void addRenderData(StarfishBlockEntity entity, @Nullable Void relatedObject, R renderState, float partialTick) {
        renderState.addGeckolibData(ROTATION, entity.getRotation());
        renderState.addGeckolibData(RANDOM_ROTATION, entity.getRandomRotation());
        if (entity.getBlockState().is(AnglingBlocks.DEAD_STARFISH)) {
            renderState.addGeckolibData(AnglingDataTickets.TEXTURE, DEAD_TEXTURE);
        }
    }

    @Override
    public void preRenderPass(RenderPassInfo<R> info, SubmitNodeCollector renderTasks) {
        super.preRenderPass(info, renderTasks);
        info.poseStack().translate(0.0F, 0.01F, 0.0F);
    }

    /** The root bone is rotated instead. */
    @Override
    protected void tryRotateByBlockstate(RenderPassInfo<R> info, PoseStack poseStack) {
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> info, BoneSnapshots bones) {
        Vec3i rotation = info.getOrDefaultGeckolibData(ROTATION, Vec3i.ZERO);
        bones.ifPresent(
            "root", bone -> bone.setRotation(rotation.getX() * Mth.DEG_TO_RAD, rotation.getY() * Mth.DEG_TO_RAD, rotation.getZ() * Mth.DEG_TO_RAD)
        );
        bones.ifPresent("starfish", bone -> bone.setRotY(info.getOrDefaultGeckolibData(RANDOM_ROTATION, 0.0).floatValue()));
    }
}
