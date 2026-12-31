package com.eightsidedsquare.angling.client;

import com.eightsidedsquare.angling.client.item.BlockEntityTint;
import com.eightsidedsquare.angling.client.item.BucketEntityTint;
import com.eightsidedsquare.angling.client.item.HasHorngus;
import com.eightsidedsquare.angling.client.item.SeaSlugBucketTint;
import com.eightsidedsquare.angling.client.item.TropicalFishBucketTint;
import com.eightsidedsquare.angling.client.model.BasicEntityModel;
import com.eightsidedsquare.angling.client.model.CrabEntityModel;
import com.eightsidedsquare.angling.client.model.DongfishEntityModel;
import com.eightsidedsquare.angling.client.model.SunfishEntityModel;
import com.eightsidedsquare.angling.client.particle.AlgaeParticle;
import com.eightsidedsquare.angling.client.particle.WormParticle;
import com.eightsidedsquare.angling.client.renderer.AnglerfishEntityRenderer;
import com.eightsidedsquare.angling.client.renderer.BasicBlockEntityRenderer;
import com.eightsidedsquare.angling.client.renderer.BasicEntityRenderer;
import com.eightsidedsquare.angling.client.renderer.FryEntityRenderer;
import com.eightsidedsquare.angling.client.renderer.NautilusEntityRenderer;
import com.eightsidedsquare.angling.client.renderer.PelicanEntityRenderer;
import com.eightsidedsquare.angling.client.renderer.SeaSlugEntityRenderer;
import com.eightsidedsquare.angling.client.renderer.StarfishBlockEntityRenderer;
import com.eightsidedsquare.angling.client.renderer.UrchinBlockEntityRenderer;
import com.eightsidedsquare.angling.common.entity.RoeBlockEntity;
import com.eightsidedsquare.angling.core.AnglingBlocks;
import com.eightsidedsquare.angling.core.AnglingEntities;
import com.eightsidedsquare.angling.core.AnglingMod;
import com.eightsidedsquare.angling.core.AnglingParticles;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.function.ToIntFunction;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class AnglingClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        registerEntityRenderers();
        registerBlockColors();
        ParticleProviderRegistry.getInstance().register(AnglingParticles.ALGAE, AlgaeParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(AnglingParticles.WORM, WormParticle.Provider::new);
        registerTintSource("block_entity", BlockEntityTint.CODEC);
        registerTintSource("bucket_entity", BucketEntityTint.CODEC);
        registerTintSource("sea_slug_bucket", SeaSlugBucketTint.CODEC);
        registerTintSource("tropical_fish_bucket", TropicalFishBucketTint.CODEC);
        Registry.register(BuiltInClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, AnglingMod.id("has_horngus"), HasHorngus.CODEC);
    }

    private static void registerTintSource(String name, MapCodec<? extends ItemTintSource> codec) {
        Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, AnglingMod.id(name), codec);
    }

    private static <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> renderer) {
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityType.getKey(type), renderer);
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(
        BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> renderer
    ) {
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), renderer);
    }

    private static void registerEntityRenderers() {
        registerEntityRenderer(AnglingEntities.FRY, FryEntityRenderer::new);
        registerEntityRenderer(AnglingEntities.SUNFISH, context -> new BasicEntityRenderer<>(context, new SunfishEntityModel()));
        registerEntityRenderer(AnglingEntities.PELICAN, PelicanEntityRenderer::new);
        registerEntityRenderer(AnglingEntities.NAUTILUS, NautilusEntityRenderer::new);
        registerEntityRenderer(AnglingEntities.SEA_SLUG, SeaSlugEntityRenderer::new);
        registerEntityRenderer(AnglingEntities.CRAB, context -> new BasicEntityRenderer<>(context, new CrabEntityModel()));
        registerEntityRenderer(AnglingEntities.DONGFISH, context -> new BasicEntityRenderer<>(context, new DongfishEntityModel()));
        registerEntityRenderer(AnglingEntities.CATFISH, context -> new BasicEntityRenderer<>(context, new BasicEntityModel<>("catfish", true)));
        registerEntityRenderer(AnglingEntities.SEAHORSE, context -> new BasicEntityRenderer<>(context, new BasicEntityModel<>("seahorse", true, "head")));
        registerEntityRenderer(AnglingEntities.BUBBLE_EYE, context -> new BasicEntityRenderer<>(context, new BasicEntityModel<>("bubble_eye", true)));
        registerEntityRenderer(
            AnglingEntities.ANOMALOCARIS, context -> new BasicEntityRenderer<>(context, new BasicEntityModel<>("anomalocaris", false, "head"))
        );
        registerEntityRenderer(AnglingEntities.ANGLERFISH, AnglerfishEntityRenderer::new);
        registerEntityRenderer(AnglingEntities.MAHI_MAHI, context -> new BasicEntityRenderer<>(context, new BasicEntityModel<>("mahi_mahi", true)));
        registerBlockEntityRenderer(AnglingEntities.STARFISH, StarfishBlockEntityRenderer::new);
        registerBlockEntityRenderer(AnglingEntities.ANEMONE, context -> new BasicBlockEntityRenderer<>(context, "anemone"));
        registerBlockEntityRenderer(AnglingEntities.URCHIN, UrchinBlockEntityRenderer::new);
    }

    private static void registerBlockColors() {
        BlockColorRegistry.register(
            List.of(
                createTintSource(data -> data instanceof RoeBlockEntity.Colors colors ? colors.primary() : -1),
                createTintSource(data -> data instanceof RoeBlockEntity.Colors colors ? colors.secondary() : -1)
            ),
            AnglingBlocks.ROE
        );
        BlockColorRegistry.register(List.of(createTintSource(data -> data instanceof Integer color ? color : -1)), AnglingBlocks.SEA_SLUG_EGGS);
    }

    private static BlockTintSource createTintSource(ToIntFunction<@Nullable Object> colorFunction) {
        return new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return -1;
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter world, BlockPos pos) {
                return ARGB.opaque(colorFunction.applyAsInt(world.getBlockEntityRenderData(pos)));
            }
        };
    }
}
