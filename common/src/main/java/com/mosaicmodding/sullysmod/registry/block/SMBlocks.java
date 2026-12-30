package com.mosaicmodding.sullysmod.registry.block;

import com.mosaicmodding.sullysmod.content.amber.*;
import com.mosaicmodding.sullysmod.content.gourd.CarvedGourdBlock;
import com.mosaicmodding.sullysmod.content.gourd.EquipableGourdBlock;
import com.mosaicmodding.sullysmod.content.gourd.GourdBlock;
import com.mosaicmodding.sullysmod.content.gourd.GourdCropBlock;
import com.mosaicmodding.sullysmod.content.petrified.PetrifiedSapling;
import com.mosaicmodding.sullysmod.core.config.SMCommonConfig;
import com.mosaicmodding.sullysmod.core.events.StrippableBlockRegistryEvent;
import com.mosaicmodding.sullysmod.registry.SMItems;
import com.mosaicmodding.sullysmod.registry.properties.SMBlockProperties;
import com.mosaicmodding.sullysmod.registry.registry_set.SimpleBlockRegistrySet;
import com.mosaicmodding.sullysmod.registry.registry_set.WoodBlockRegistrySet;
import com.mosaicmodding.sullysmod.registry.registry_set.system.AbstractBlockRegSet;
import com.mosaicmodding.sullysmod.registry.registry_set.system.BlockPart;
import net.mehvahdjukaar.moonlight.api.misc.EventCalled;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.List;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;
import static com.mosaicmodding.sullysmod.registry.properties.SMBlockProperties.*;

public class SMBlocks {
    public static final List<AbstractBlockRegSet<?>> REG_SETS = new ArrayList<>();

    //TODO maybe add block type registration (in case it gets important at some point, then we already have it)

    public static final RegSupplier<Block> AMBER = RegHelper.registerBlock(path("amber"), () -> new AmberBlock(AMBER(false)));
    public static final RegSupplier<Block> AMBER_SOLID = RegHelper.registerBlockWithItem(path("amber_solid"), () -> new AmberBlockSolid(AMBER(true)));
    public static final RegSupplier<Block> ROUGH_AMBER = RegHelper.registerBlockWithItem(path("rough_amber"), () -> new AmberDecorationBlock(AMBER_DECORATION()));
    public static final RegSupplier<Block> AMBER_CAULDRON = RegHelper.registerBlock(path("amber_cauldron"), () -> new AmberLayeredCauldronBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON)));

    public static final SimpleBlockRegistrySet AMBER_BLOCK_SET = new SimpleBlockRegistrySet.Builder("amber", SMCommonConfig.AMBER_BLOCKS.getSecond(), SMBlockProperties::AMBER_DECORATION, ROUGH_AMBER)
            .modifyFactory(BlockPart.PLANKS_OR_BASE, () -> AmberDecorationBlock::new)
            .modifyFactory(BlockPart.STAIRS, () -> AmberStairBlock::new)
            .modifyFactory(BlockPart.SLAB, () -> AmberSlabBlock::new)
            .modifyFactory(BlockPart.WALL, () -> AmberWallBlock::new)
            .modifyFactory(BlockPart.PILLAR, () -> AmberRotatedPillarBlock::new)
            .modifyFactory(BlockPart.CHISELED, () -> AmberDecorationBlock::new)
            .build();

    //TODO check which block should not require the correct tool for drop
    public static final WoodBlockRegistrySet PETRIFIED_WOOD_BLOCK_SET = new WoodBlockRegistrySet.Builder(
            "petrified",
            SMCommonConfig.PETRIFIED_TREES.getSecond(),
            SMWoodTypes.PETRIFIED,
            SMBlockProperties::PETRIFIED,
            () -> new PetrifiedSapling(SAPLING()))
            .modifyProperties(BlockPart.LOG, () -> PETRIFIED_LOGS(MapColor.TERRACOTTA_ORANGE, MapColor.COLOR_BROWN))
            .modifyProperties(BlockPart.STRIPPED_WOOD, () -> PETRIFIED().mapColor(MapColor.TERRACOTTA_ORANGE))
            .modifyProperties(BlockPart.WOOD, () -> PETRIFIED().mapColor(MapColor.COLOR_BROWN))
            .modifyButtonPressedTicks(20)
            .build();

    public static final RegSupplier<Block> CARVED_MINIMU_GOURD = RegHelper.registerBlockWithItem(path("minimu_gourd_carved"), () -> new EquipableGourdBlock(GOURD(MapColor.COLOR_PINK, false)));
    public static final RegSupplier<Block> MINIMU_GOURD = RegHelper.registerBlockWithItem(path("minimu_gourd"), () -> new GourdBlock(CARVED_MINIMU_GOURD, SMItems.MINIMU_SEEDS, GOURD(MapColor.COLOR_PINK, false)));
    public static final RegSupplier<Block> MINIMU_GOURD_LANTERN = RegHelper.registerBlockWithItem(path("minimu_gourd_lantern"), () -> new CarvedGourdBlock(GOURD(MapColor.COLOR_PINK, true)));
    public static final RegSupplier<Block> MINIMU_GOURD_CROP = RegHelper.registerBlock(path("minimu_crop"), () -> new GourdCropBlock(MINIMU_GOURD, SMItems.MINIMU_SEEDS, CROP()));

    public static final RegSupplier<Block> CARVED_GIGANTO_GOURD = RegHelper.registerBlockWithItem(path("giganto_gourd_carved"), () -> new EquipableGourdBlock(GOURD(MapColor.COLOR_LIGHT_GREEN, false)));
    public static final RegSupplier<Block> GIGANTO_GOURD = RegHelper.registerBlockWithItem(path("giganto_gourd"), () -> new GourdBlock(CARVED_GIGANTO_GOURD, SMItems.GIGANTO_SEEDS, GOURD(MapColor.COLOR_LIGHT_GREEN, false)));
    public static final RegSupplier<Block> GIGANTO_GOURD_LANTERN = RegHelper.registerBlockWithItem(path("giganto_gourd_lantern"), () -> new CarvedGourdBlock(GOURD(MapColor.COLOR_LIGHT_GREEN, true)));
    public static final RegSupplier<Block> GIGANTO_GOURD_CROP = RegHelper.registerBlock(path("giganto_crop"), () -> new GourdCropBlock(GIGANTO_GOURD, SMItems.GIGANTO_SEEDS, CROP()));

    public static void addStrippableBlocks(StrippableBlockRegistryEvent event) {
        event.register(PETRIFIED_WOOD_BLOCK_SET.getLog(), PETRIFIED_WOOD_BLOCK_SET.getStrippedLog(), true);
        event.register(PETRIFIED_WOOD_BLOCK_SET.getWood(), PETRIFIED_WOOD_BLOCK_SET.getStrippedWood(), true);
    }

    @EventCalled
    public static void registerExtraBEStates(RegHelper.ExtraBEStatesEvent event) {
        REG_SETS.forEach(set -> {
            if (set instanceof WoodBlockRegistrySet woodSet) {
                woodSet.bindSignsToBE(event);
            }
        });
    }

    private static void initBlockSets() {
        REG_SETS.add(AMBER_BLOCK_SET);
        REG_SETS.add(PETRIFIED_WOOD_BLOCK_SET);
    }

    public static void init() {
        initBlockSets();
        RegHelper.addExtraBEBlockStatesRegistration(SMBlocks::registerExtraBEStates);
    }
}
