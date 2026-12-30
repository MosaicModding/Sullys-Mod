package com.mosaicmodding.sullysmod.server.recipes;

import com.mosaicmodding.sullysmod.SullysMod;
import com.mosaicmodding.sullysmod.core.config.SMCommonConfig;
import com.mosaicmodding.sullysmod.registry.SMArtifacts;
import com.mosaicmodding.sullysmod.registry.block.SMBlocks;
import com.mosaicmodding.sullysmod.registry.SMItems;
import com.mosaicmodding.sullysmod.registry.registry_set.SimpleBlockRegistrySet;
import com.mosaicmodding.sullysmod.registry.registry_set.WoodBlockRegistrySet;
import com.mosaicmodding.sullysmod.registry.registry_set.system.BlockPart;
import com.mosaicmodding.sullysmod.server.fabricated_conditions.DatagenConfigFlagCondition;
import dev.uraneptus.chromatica_recipe.provider.ChromaticaRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.AndCondition;
import net.neoforged.neoforge.common.conditions.ICondition;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class SMRecipeGen extends ChromaticaRecipeProvider {

    public SMRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(SullysMod.ID, output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {
        SMBlocks.REG_SETS.forEach(set -> {
            if (set instanceof SimpleBlockRegistrySet blockRegistrySet) {
                createForBlockSet(blockRegistrySet, recipeOutput);
            }
            if (set instanceof WoodBlockRegistrySet woodBlockRegistrySet) {
                createForWoodSet(woodBlockRegistrySet, recipeOutput);
            }
        });

        cookingRecipes(SMItems.LANTERNFISH.get(), SMItems.COOKED_LANTERNFISH.get(), 0.35F, withFeature(SMCommonConfig.LANTERNFISH.getSecond(), recipeOutput));
        cookingRecipes(SMItems.BUG_MEAT.get(), SMItems.COOKED_BUG_MEAT.get(), 0.35F, withFeature(SMCommonConfig.BUG_MEAT.getSecond(), recipeOutput));
        cookingRecipes(SMItems.PIRANHA.get(), SMItems.COOKED_PIRANHA.get(), 0.35F, withFeature(SMCommonConfig.PIRANHA.getSecond(), recipeOutput));

        convertRecipe(RecipeCategory.MISC, SMArtifacts.LOST_SKETCHBOOK.get(), () -> Items.PAPER, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.MISC, SMArtifacts.LOST_JOURNAL.get(), () -> Items.PAPER, 2, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.MISC, SMArtifacts.LOST_RECIPE_BOOK.get(), () -> Items.PAPER, 2, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.MISC, SMArtifacts.LOST_BAG.get(), () -> Items.STRING, 4, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.MISC, SMArtifacts.TORN_CLOTH.get(), () -> Items.STRING, 4, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.MISC, SMArtifacts.SMALL_DIAMOND_GEODE.get(), () -> Items.DIAMOND, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.MISC, SMArtifacts.SMALL_EMERALD_GEODE.get(), () -> Items.EMERALD, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.MISC, SMArtifacts.SMALL_GEODE.get(), () -> Items.AMETHYST_SHARD, 3, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        /*
        convertRecipe(RecipeCategory.MISC, SMArtifacts.TINY_ANCIENT_SKULL.getFirst().get(), () -> Items.BONE_MEAL, 3, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.MISC, SMArtifacts.CRACKED_ANCIENT_SKULL.getFirst().get(), () -> Items.BONE_MEAL, 5, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.MISC, SMArtifacts.CRESTED_ANCIENT_SKULL.getFirst().get(), () -> Items.BONE_MEAL, 5, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.MISC, SMArtifacts.FLATBILLED_ANCIENT_SKULL.getFirst().get(), () -> Items.BONE_MEAL, 5, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.MISC, SMArtifacts.GIGANTIC_ANCIENT_SKULL.getFirst().get(), () -> Items.BONE_MEAL, 5, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.MISC, SMArtifacts.HORNED_ANCIENT_SKULL.getFirst().get(), () -> Items.BONE_MEAL, 5, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.MISC, SMArtifacts.LONG_ANCIENT_SKULL.getFirst().get(), () -> Items.BONE_MEAL, 5, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.MISC, SMArtifacts.WIDE_ANCIENT_SKULL.getFirst().get(), () -> Items.BONE_MEAL, 5, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.MISC, SMArtifacts.RIBBED_ANCIENT_SKULL.getFirst().get(), () -> Items.BONE_MEAL, 5, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.MISC, SMArtifacts.UNICORN_ANCIENT_SKULL.getFirst().get(), () -> Items.BONE_MEAL, 5, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.MISC, SMArtifacts.SNOUTED_ANCIENT_SKULL.getFirst().get(), () -> Items.BONE_MEAL, 5, withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
         */
        
        fixArtifactRecipe(SMArtifacts.FIXABLE_VASE.getLeft().get(), () -> Items.BRICK, SMArtifacts.FIXABLE_VASE.getRight().get(), recipeOutput);
        fixArtifactRecipe(SMArtifacts.FIXABLE_CUP.getLeft().get(), () -> Items.BRICK, SMArtifacts.FIXABLE_CUP.getRight().get(), recipeOutput);
        fixArtifactRecipe(SMArtifacts.FIXABLE_BOWL.getLeft().get(), () -> Items.BRICK, SMArtifacts.FIXABLE_BOWL.getRight().get(), recipeOutput);

        lanternRecipe(RecipeCategory.DECORATIONS, SMBlocks.CARVED_MINIMU_GOURD.get(), SMBlocks.MINIMU_GOURD_LANTERN.get(), withFeature(SMCommonConfig.GOURDS.getSecond(), recipeOutput));
        lanternRecipe(RecipeCategory.DECORATIONS, SMBlocks.CARVED_GIGANTO_GOURD.get(), SMBlocks.GIGANTO_GOURD_LANTERN.get(), withFeature(SMCommonConfig.GOURDS.getSecond(), recipeOutput));

        convertRecipe(RecipeCategory.FOOD, SMBlocks.MINIMU_GOURD.get(), SMItems.MINIMU_SEEDS.get(), 4, withFeature(SMCommonConfig.GOURDS.getSecond(), recipeOutput));
        convertRecipe(RecipeCategory.FOOD, SMBlocks.GIGANTO_GOURD.get(), SMItems.GIGANTO_SEEDS.get(), 4, withFeature(SMCommonConfig.GOURDS.getSecond(), recipeOutput));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, Items.ARROW, 4)
                .define('#', Items.STICK).define('X', SMArtifacts.ARROWHEAD.get()).define('Y', Items.FEATHER)
                .pattern("X").pattern("#").pattern("Y")
                .unlockedBy(getHasName(Items.FEATHER), has(Items.FEATHER))
                .unlockedBy(getHasName(SMArtifacts.ARROWHEAD.get()), has(SMArtifacts.ARROWHEAD.get()))
                .save(withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, SMItems.GOURD_STEW.get())
                .requires(SMItems.MINIMU_SLICE.get())
                .requires(SMItems.GIGANTO_SLICE.get())
                .requires(Items.BOWL)
                .unlockedBy(getHasName(SMItems.MINIMU_SLICE.get()), has(SMItems.MINIMU_SLICE.get()))
                .unlockedBy(getHasName(SMItems.GIGANTO_SLICE.get()), has(SMItems.GIGANTO_SLICE.get()))
                .save(withFeature(SMCommonConfig.GOURDS.getSecond(), recipeOutput));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, Items.ARROW, 4)
                .define('#', Items.STICK).define('X', SMItems.PIRANHA_TOOTH.get()).define('Y', Items.FEATHER)
                .pattern("X").pattern("#").pattern("Y")
                .unlockedBy(getHasName(Items.FEATHER), has(Items.FEATHER))
                .unlockedBy(getHasName(SMItems.PIRANHA_TOOTH.get()), has(SMItems.PIRANHA_TOOTH.get()))
                .save(withFeature(SMCommonConfig.PIRANHA.getSecond(), recipeOutput), path("arrow_from_piranha_tooth"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, SMItems.THROWING_KNIFE.get())
                .define('#', Items.STICK).define('X', SMItems.PIRANHA_TOOTH.get())
                .pattern(" X").pattern("# ")
                .unlockedBy(getHasName(SMItems.PIRANHA_TOOTH.get()), has(SMItems.PIRANHA_TOOTH.get()))
                .save(withFeature(SMCommonConfig.THROWING_KNIFE.getSecond(), recipeOutput));
    }

    private void createForBlockSet(SimpleBlockRegistrySet blockSet, RecipeOutput recipeOutput) {
        var baseIngredient = blockSet.getBaseIngredient().get();
        var bricksOptional = blockSet.getBlock(BlockPart.PLANKS_OR_BASE);
        if (bricksOptional.isEmpty()) return;
        var bricks = bricksOptional.get().get();
        
        bricksLikeBlockRecipe(baseIngredient, bricks, withFeature(blockSet.feature, recipeOutput));
        stonecutterRecipes(baseIngredient, bricks, 1, withFeature(blockSet.feature, recipeOutput));

        blockSet.getBlock(BlockPart.STAIRS).ifPresent(stairs -> {
            stairRecipes(bricks, stairs.get(), withFeature(blockSet.feature, recipeOutput));
            stonecutterRecipes(baseIngredient, stairs.get(), 1, withFeature(blockSet.feature, recipeOutput));
            stonecutterRecipes(bricks, stairs.get(), 1, withFeature(blockSet.feature, recipeOutput));
        });
        
        blockSet.getBlock(BlockPart.SLAB).ifPresent(slab -> {
            slabRecipes(bricks, slab.get(), withFeature(blockSet.feature, recipeOutput));
            stonecutterRecipes(baseIngredient, slab.get(), 2, withFeature(blockSet.feature, recipeOutput));
            stonecutterRecipes(bricks, slab.get(), 2, withFeature(blockSet.feature, recipeOutput));
        });

        blockSet.getBlock(BlockPart.WALL).ifPresent(wall -> {
            wall(withFeature(blockSet.feature, recipeOutput), RecipeCategory.BUILDING_BLOCKS, wall.get(), bricks);
            stonecutterRecipes(baseIngredient, wall.get(), 1, withFeature(blockSet.feature, recipeOutput));
            stonecutterRecipes(bricks, wall.get(), 1, withFeature(blockSet.feature, recipeOutput));
        });

        blockSet.getBlock(BlockPart.PILLAR).ifPresent(pillar -> {
            pillarRecipes(bricks, pillar.get(), withFeature(blockSet.feature, recipeOutput));
            stonecutterRecipes(baseIngredient, pillar.get(), 1, withFeature(blockSet.feature, recipeOutput));
            stonecutterRecipes(bricks, pillar.get(), 1, withFeature(blockSet.feature, recipeOutput));
        });

        blockSet.getBlock(BlockPart.CHISELED).ifPresent(chiseled -> {
            chiseled(withFeature(blockSet.feature, recipeOutput), RecipeCategory.BUILDING_BLOCKS, chiseled.get(), bricks);
            stonecutterRecipes(baseIngredient, chiseled.get(), 1, withFeature(blockSet.feature, recipeOutput));
            stonecutterRecipes(bricks, chiseled.get(), 1, withFeature(blockSet.feature, recipeOutput));
        });
    }

    private void createForWoodSet(WoodBlockRegistrySet blockSet, RecipeOutput recipeOutput) {
        var featureOutput = withFeature(blockSet.feature, recipeOutput);
        var planks = blockSet.getPlanks().get();
        planksFromLogsRecipe(blockSet.getLogsTagBundle().itemTag(), planks, featureOutput);
        woodFromLogsRecipe(blockSet.getLog().get(), blockSet.getWood().get(), featureOutput);
        woodFromLogsRecipe(blockSet.getStrippedLog().get(), blockSet.getStrippedWood().get(), featureOutput);
        slabRecipes(planks, blockSet.getSlab().get(), featureOutput);
        stairRecipes(planks, blockSet.getStairs().get(), featureOutput);
        fenceRecipe(planks, blockSet.getFence().get(), featureOutput);

        //TODO by default this uses Redstone category. However woodset buttons should be in BuildingBlocks
        buttonRecipes(planks, blockSet.getButton().get(), featureOutput);
        pressurePlateRecipe(planks, blockSet.getPressurePlate().get(), featureOutput);
        doorRecipe(planks, blockSet.getDoor().get(), featureOutput);
        trapdoorRecipe(planks, blockSet.getTrapdoor().get(), featureOutput);
        fenceGateRecipe(planks, blockSet.getFenceGate().get(), featureOutput);
        signRecipe(planks, blockSet.getSign().getLeft().get(), featureOutput);
        hangingSignRecipe(planks, blockSet.getHangingSign().getLeft().get(), featureOutput);
    }

    //MOVETO Chromatica
    protected void lanternRecipe(RecipeCategory category, ItemLike input, ItemLike result, RecipeOutput output) {
        ShapelessRecipeBuilder.shapeless(category, result)
                .requires(input).requires(Items.TORCH)
                .unlockedBy(getHasName(input), has(input))
                .unlockedBy(getHasName(Items.TORCH), has(Items.TORCH))
                .save(output);
    }

    protected void fixArtifactRecipe(ItemLike broken, ItemLike repairCost, ItemLike result, RecipeOutput recipeOutput) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, result)
                .define('#', repairCost)
                .define('X', broken)
                .pattern(" # ")
                .pattern("#X#")
                .pattern(" # ")
                .unlockedBy(getHasName(broken), has(broken))
                .save(withFeature(SMCommonConfig.ARTIFACTS.getSecond(), recipeOutput));
    }
    
    private RecipeOutput withFeature(String feature, RecipeOutput output) {
        return output.withConditions(new DatagenConfigFlagCondition(feature));
    }

    private RecipeOutput withFeatures(List<String> features, RecipeOutput output) {
        if (features.isEmpty()) return output;
        List<ICondition> list = new ArrayList<>();
        for (var feat : features) {
            list.add(new DatagenConfigFlagCondition(feat));
        }
        return output.withConditions(new AndCondition(list));
    }

}
