package com.eightsidedsquare.angling.core;

import com.eightsidedsquare.angling.common.block.AlgaeBlock;
import com.eightsidedsquare.angling.common.block.AnemoneBlock;
import com.eightsidedsquare.angling.common.block.ClamBlock;
import com.eightsidedsquare.angling.common.block.OystersBlock;
import com.eightsidedsquare.angling.common.block.PapyrusBlock;
import com.eightsidedsquare.angling.common.block.RoeBlock;
import com.eightsidedsquare.angling.common.block.SeaSlugEggsBlock;
import com.eightsidedsquare.angling.common.block.StarfishBlock;
import com.eightsidedsquare.angling.common.block.UrchinBlock;
import com.eightsidedsquare.angling.common.block.WaterFloatingPlant;
import com.eightsidedsquare.angling.common.block.WormyDirtBlock;
import com.eightsidedsquare.angling.common.block.WormyMudBlock;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class AnglingBlocks {
    public static final Block ROE = register(
        "roe",
        RoeBlock::new,
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_ORANGE)
            .noCollision()
            .noOcclusion()
            .instabreak()
            .sound(BlockSoundSets.FROGSPAWN)
            .pushReaction(PushReaction.POPPED)
    );
    public static final Block SEA_SLUG_EGGS = register(
        "sea_slug_eggs", SeaSlugEggsBlock::new, BlockBehaviour.Properties.ofFullCopy(ROE).offsetType(BlockBehaviour.OffsetType.XZ).dynamicShape()
    );
    public static final Block DUCKWEED = register("duckweed", WaterFloatingPlant::new, floatingPlant(MapColor.COLOR_LIGHT_GREEN));
    public static final Block ALGAE = register(
        "algae",
        AlgaeBlock::new,
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GREEN)
            .replaceable()
            .sound(BlockSoundSets.FROGSPAWN)
            .noCollision()
            .noOcclusion()
            .strength(0.1F)
            .randomTicks()
            .ignitedByLava()
            .pushReaction(PushReaction.POPPED)
    );
    public static final Block WORMY_DIRT = register("wormy_dirt", WormyDirtBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT));
    public static final Block WORMY_MUD = register("wormy_mud", WormyMudBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.MUD));
    public static final Block OYSTERS = register(
        "oysters",
        OystersBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5F).noOcclusion().sound(AnglingSounds.SHELL_SOUND_SET)
    );
    public static final Block STARFISH = register(
        "starfish",
        settings -> new StarfishBlock(settings, false),
        waterPlant(MapColor.SNOW).strength(0.1F).noCollision().sound(AnglingSounds.SHELL_SOUND_SET).randomTicks()
    );
    public static final Block DEAD_STARFISH = register(
        "dead_starfish", settings -> new StarfishBlock(settings, true), BlockBehaviour.Properties.ofFullCopy(STARFISH)
    );
    public static final Block CLAM = register(
        "clam",
        ClamBlock::new,
        waterPlant(MapColor.SNOW).sound(AnglingSounds.SHELL_SOUND_SET).offsetType(BlockBehaviour.OffsetType.XZ).strength(0.05F)
    );
    public static final Block ANEMONE = register(
        "anemone",
        AnemoneBlock::new,
        waterPlant(MapColor.SNOW).strength(0.1F).noCollision().sound(BlockSoundSets.SLIME_BLOCK).randomTicks()
    );
    public static final Block URCHIN = register(
        "urchin",
        UrchinBlock::new,
        waterPlant(MapColor.TERRACOTTA_BLUE).strength(0.1F).noCollision().sound(AnglingSounds.SHELL_SOUND_SET)
    );
    public static final Block SARGASSUM = register("sargassum", WaterFloatingPlant::new, floatingPlant(MapColor.COLOR_YELLOW));
    public static final Block PAPYRUS = register(
        "papyrus",
        PapyrusBlock::new,
        waterPlant(MapColor.COLOR_GREEN)
            .instabreak()
            .noCollision()
            .sound(BlockSoundSets.AZALEA)
            .randomTicks()
            .offsetType(BlockBehaviour.OffsetType.XZ)
            .dynamicShape()
    );

    private static BlockBehaviour.Properties floatingPlant(MapColor color) {
        return BlockBehaviour.Properties.of()
            .mapColor(color)
            .replaceable()
            .instabreak()
            .noOcclusion()
            .noCollision()
            .sound(BlockSoundSets.WET_GRASS)
            .ignitedByLava()
            .pushReaction(PushReaction.POPPED);
    }

    private static BlockBehaviour.Properties waterPlant(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).noOcclusion().pushReaction(PushReaction.POPPED);
    }

    private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties settings) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, AnglingMod.id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(settings.setId(key)));
    }

    public static void init() {
    }
}
