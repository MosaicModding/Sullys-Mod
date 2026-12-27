package com.mosaicmodding.sullysmod.registry.properties;

import com.mosaicmodding.sullysmod.registry.datapack.SMTags;
import dev.uraneptus.chromatica.ChromaticaBlockProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class SMBlockProperties {
    public static ChromaticaBlockProperties AMBER(boolean isSolid) {
        return ChromaticaBlockProperties.of()
                .strength(isSolid ? 4.3F : 1.3F, 3F)
                .mapColor(MapColor.COLOR_ORANGE)
                .requiresCorrectToolForDrops()
                .randomTicks()
                .noOcclusion()
                .dynamicShape()
                .isViewBlocking(SMBlockProperties::always)
                .needsPickaxe()
                .setRenderType(ChromaticaBlockProperties.BlockRenderType.TRANSLUCENT);
    }

    public static ChromaticaBlockProperties AMBER_DECORATION() {
        return ChromaticaBlockProperties.of()
                .strength(1.3F, 3F)
                .mapColor(MapColor.COLOR_ORANGE)
                .requiresCorrectToolForDrops()
                .randomTicks()
                .dynamicShape()
                .needsPickaxe()
                .lootDropSelf();
    }

    public static ChromaticaBlockProperties GOURD(MapColor color, boolean lantern) {
        return ChromaticaBlockProperties.of()
                .mapColor(color)
                .instrument(NoteBlockInstrument.DIDGERIDOO)
                .strength(1.0F)
                .sound(SoundType.WOOD)
                .lightLevel(state -> lantern ? 15 : 0)
                .pushReaction(PushReaction.DESTROY)
                .isValidSpawn(SMBlockProperties::always)
                .needsAxe()
                .lootDropSelf();
    }

    public static ChromaticaBlockProperties PETRIFIED() {
        return ChromaticaBlockProperties.of()
                .instrument(NoteBlockInstrument.BASEDRUM)
                .strength(2.0F, 6.0F)
                /*todo .sound(SMSounds.PETRIFIED_WOOD)*/
                .mapColor(MapColor.TERRACOTTA_ORANGE)
                .requiresCorrectToolForDrops()
                .needsPickaxe()
                .lootDropSelf()
                .addTag(SMTags.Blocks.IS_PETRIFIED); //TODO duplication should probably be disabled for this one -> Tessera feature
    }

    public static ChromaticaBlockProperties PETRIFIED_LOGS(MapColor topColor, MapColor sideColor) {
        return ChromaticaBlockProperties.copy(PETRIFIED()).mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? topColor : sideColor);
    }

    public static ChromaticaBlockProperties ARTIFACT_FLOWER() {
        return ChromaticaBlockProperties.copy(Blocks.POPPY).lootDropSelf().setCutout();
    }

    public static ChromaticaBlockProperties GOLDEN_GOBLET() {
        return ChromaticaBlockProperties.of()
                .instabreak()
                .pushReaction(PushReaction.DESTROY)
                .sound(SoundType.METAL)
                .mapColor(MapColor.GOLD)
                .lootDropSelf();
    }
    public static ChromaticaBlockProperties FAMILIAR_CUBE() {
        return ChromaticaBlockProperties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F, 6.0F)
                .sound(SoundType.METAL)
                .lootDropSelf();
    }
    public static ChromaticaBlockProperties IDOL(MapColor color) {
        return ChromaticaBlockProperties.of()
                .mapColor(color)
                .strength(1.5F, 6.0F)
                .lootDropSelf();
    }

    public static ChromaticaBlockProperties GOLDEN_IDOL() {
        return ChromaticaBlockProperties.of()
                .strength(3.0F, 6.0F)
                .sound(SoundType.METAL)
                .mapColor(MapColor.GOLD)
                .emissiveRendering(SMBlockProperties::always)
                .lightLevel(state -> 6)
                .lootDropSelf();
    }

    public static ChromaticaBlockProperties BRICKS_DEFAULT() {
        return ChromaticaBlockProperties.copy(Blocks.STONE_BRICKS).needsPickaxe().lootDropSelf();
    }

    public static ChromaticaBlockProperties FLOWER_POT() {
        return ChromaticaBlockProperties.of()
                .instabreak()
                .noOcclusion()
                .pushReaction(PushReaction.DESTROY)
                .setCutout();
    }

    public static ChromaticaBlockProperties SAPLING() {
        return ChromaticaBlockProperties.of()
                .mapColor(MapColor.PLANT)
                .noCollission()
                .randomTicks()
                .instabreak()
                .sound(SoundType.GRASS)
                .pushReaction(PushReaction.DESTROY)
                .lootDropSelf()
                .setCutout();
    }

    public static ChromaticaBlockProperties CROP() {
        return ChromaticaBlockProperties.of()
                .mapColor(MapColor.PLANT)
                .noCollission()
                .randomTicks()
                .instabreak()
                .sound(SoundType.HARD_CROP)
                .pushReaction(PushReaction.DESTROY)
                .setCutout();
    }

    public static boolean never(BlockState state, BlockGetter getter, BlockPos pos) {
        return false;
    }
    public static boolean never(BlockState state, BlockGetter getter, BlockPos pos, EntityType<?> entity) {return false;}
    public static boolean always(BlockState state, BlockGetter getter, BlockPos pos) {return true;}
    public static boolean always(BlockState state, BlockGetter getter, BlockPos pos, EntityType<?> entity) {return true;}
}
