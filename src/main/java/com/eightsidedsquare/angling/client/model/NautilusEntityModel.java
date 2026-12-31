package com.eightsidedsquare.angling.client.model;

import com.eightsidedsquare.angling.common.entity.NautilusEntity;
import com.geckolib.animation.state.BoneSnapshot;
import net.minecraft.util.Mth;

public class NautilusEntityModel extends BasicEntityModel<NautilusEntity> {
    public NautilusEntityModel() {
        super("nautilus", true);
    }

    @Override
    protected void poseOutOfWater(BoneSnapshot root) {
        root.setRotZ(-Mth.HALF_PI);
        root.setTranslateY(-1.5F);
    }
}
