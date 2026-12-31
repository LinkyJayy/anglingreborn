package com.eightsidedsquare.angling.client.model;

import com.eightsidedsquare.angling.core.AnglingMod;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animation.state.BoneSnapshot;
import com.geckolib.constant.DataTickets;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

public class BasicEntityModel<T extends LivingEntity & GeoAnimatable> extends GeoModel<T> {
    private final Identifier model;
    private final Identifier texture;
    private final Identifier animation;
    private final boolean liesOutOfWater;
    @Nullable
    private final String head;

    public BasicEntityModel(String name, boolean liesOutOfWater, @Nullable String head) {
        this.model = AnglingMod.id(name);
        this.texture = AnglingMod.id("textures/entity/" + name + "/" + name + ".png");
        this.animation = AnglingMod.id(name);
        this.liesOutOfWater = liesOutOfWater;
        this.head = head;
    }

    public BasicEntityModel(String name, boolean liesOutOfWater) {
        this(name, liesOutOfWater, null);
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return this.model;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return renderState.getOrDefaultGeckolibData(AnglingDataTickets.TEXTURE, this.texture);
    }

    @Override
    public Identifier getAnimationResource(T entity) {
        return this.animation;
    }

    /** Overrides the texture depending on the variant of the entity. */
    @Nullable
    protected Identifier getVariantTexture(T entity) {
        return null;
    }

    @Override
    public void addAdditionalStateData(T entity, @Nullable Object relatedObject, GeoRenderState renderState) {
        super.addAdditionalStateData(entity, relatedObject, renderState);
        renderState.addGeckolibData(AnglingDataTickets.IN_WATER, entity.isInWater());
        Identifier variantTexture = this.getVariantTexture(entity);
        if (variantTexture != null) {
            renderState.addGeckolibData(AnglingDataTickets.TEXTURE, variantTexture);
        }
    }

    /** Poses the bones that depend on the state of the entity, after the animations are applied. */
    public void poseBones(GeoRenderState renderState, BoneSnapshots bones) {
        if (this.liesOutOfWater && !renderState.getOrDefaultGeckolibData(AnglingDataTickets.IN_WATER, true)) {
            bones.ifPresent("root", this::poseOutOfWater);
        }

        if (this.head != null) {
            bones.ifPresent(this.head, bone -> {
                bone.setRotX(-renderState.getOrDefaultGeckolibData(DataTickets.ENTITY_PITCH, 0.0F) * Mth.DEG_TO_RAD);
                bone.setRotY(-renderState.getOrDefaultGeckolibData(DataTickets.ENTITY_YAW, 0.0F) * Mth.DEG_TO_RAD);
            });
        }
    }

    protected void poseOutOfWater(BoneSnapshot root) {
        root.setRotZ(Mth.HALF_PI);
    }
}
