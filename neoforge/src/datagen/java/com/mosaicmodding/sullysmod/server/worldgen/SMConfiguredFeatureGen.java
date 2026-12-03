package com.mosaicmodding.sullysmod.server.worldgen;

import com.google.common.collect.ImmutableList;
import com.mosaicmodding.sullysmod.content.petrified.PetrifiedTreeConfig;
import com.mosaicmodding.sullysmod.content.petrified.PetrifiedTreeGravelDecorator;
import com.mosaicmodding.sullysmod.registry.SMBlocks;
import com.mosaicmodding.sullysmod.registry.SMWorldgenFeatures;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.*;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.FancyTrunkPlacer;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.List;
import java.util.OptionalInt;

import static com.mosaicmodding.sullysmod.registry.datapack.SMWorldgenFeatureDefinitions.*;

public class SMConfiguredFeatureGen {

    public static void add(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        context.register(PETRIFIED_TREE_SAPLING.getLeft(),
                addTreeConfig(new TreeConfiguration.TreeConfigurationBuilder(
                        BlockStateProvider.simple(SMBlocks.PETRIFIED_WOOD_BLOCK_SET.getLog().get()),
                        new FancyTrunkPlacer(3, 11, 0),
                        BlockStateProvider.simple(Blocks.AIR),
                        new FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(4), 4),
                        new TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(4)))
                        .decorators(ImmutableList.of(new PetrifiedTreeGravelDecorator()))
                )
        );

        Holder<ConfiguredFeature<?, ?>> amberConfig = Holder.direct(new ConfiguredFeature<>(SMWorldgenFeatures.AMBER_BLOB.get(), NoneFeatureConfiguration.INSTANCE));
        var amberPlacement = Holder.direct(new PlacedFeature(amberConfig, List.of(BlockPredicateFilter.forPredicate(
                BlockPredicate.allOf(BlockPredicate.matchesBlocks(Blocks.AIR))))));

        context.register(PETRIFIED_TREE.getLeft(), new ConfiguredFeature<>(SMWorldgenFeatures.PETRIFIED_TREE.get(), new PetrifiedTreeConfig(amberPlacement)));

        context.register(ARTIFACT_GRAVEL.getLeft(),  new ConfiguredFeature<>(Feature.RANDOM_PATCH, new RandomPatchConfiguration(
                32, 4, 2,
                PlacementUtils.filtered(SMWorldgenFeatures.ARTIFACT_GRAVEL.get(),
                        new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.SUSPICIOUS_GRAVEL)),
                        BlockPredicate.allOf(
                                BlockPredicate.matchesBlocks(Blocks.GRAVEL),
                                BlockPredicate.solid(Direction.DOWN.getNormal()),
                                BlockPredicate.matchesBlocks(Direction.UP.getNormal(), Blocks.AIR)
                        )
                ))));
    }

    private static ConfiguredFeature<?, ?> addOreConfig(Feature<OreConfiguration> feature, List<OreConfiguration.TargetBlockState> targetList, int veinSize, float airDiscardChance) {
        return new ConfiguredFeature<>(feature, new OreConfiguration(targetList, veinSize, airDiscardChance));
    }

    private static ConfiguredFeature<?, ?> addTreeConfig(TreeConfiguration.TreeConfigurationBuilder treeBuilder) {
        return new ConfiguredFeature<>(Feature.TREE, treeBuilder.build());
    }
}
