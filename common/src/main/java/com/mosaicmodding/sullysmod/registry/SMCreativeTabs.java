package com.mosaicmodding.sullysmod.registry;

import com.mosaicmodding.sullysmod.SullysMod;
import com.mosaicmodding.sullysmod.core.SMUtils;
import com.mosaicmodding.sullysmod.core.config.SMClientConfig;
import com.mosaicmodding.sullysmod.core.config.SMCommonConfig;
import com.mosaicmodding.sullysmod.core.constants.SMTextDefinitions;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.moonlight.api.platform.TabAdderHelper;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;
import static com.mosaicmodding.sullysmod.registry.SMItems.*;
import static com.mosaicmodding.sullysmod.registry.block.SMBlocks.*;

public class SMCreativeTabs {

    public static final RegSupplier<CreativeModeTab> CONTENT_TAB = RegHelper.registerCreativeModeTab(path(SullysMod.ID), builder ->
        builder.title(SMTextDefinitions.MOD_TAB).icon(() -> CARVED_MINIMU_GOURD.get().asItem().getDefaultInstance()).build()
    );

    public static final RegSupplier<CreativeModeTab> ARTIFACTS_TAB = RegHelper.registerCreativeModeTab(path(SullysMod.ID).withSuffix("_artifacts"), builder ->
            builder.title(SMTextDefinitions.ARTIFACTS_TAB).icon(() -> SMArtifacts.BROKEN_FANCY_DAGGER.get().asItem().getDefaultInstance()).build()
    );

    public static void registerItemsToTabs(RegHelper.ItemToTabEvent event) {
        var tabAdder = new TabAdderHelper(event, SMCommonConfig.HOLDER).intoSingleTab(SMClientConfig.USE_DEDICATED_MOD_TAB.get() ? CONTENT_TAB.getKey() : null);

        tabAdder.after(Items.BLAZE_SPAWN_EGG, CreativeModeTabs.SPAWN_EGGS, SMCommonConfig.BOULDERING_ZOMBIE.getSecond(), BOULDERING_ZOMBIE_SPAWN_EGG);
        tabAdder.after(Items.IRON_GOLEM_SPAWN_EGG, CreativeModeTabs.SPAWN_EGGS, SMCommonConfig.LANTERNFISH.getSecond(), LANTERNFISH_SPAWN_EGG);
        tabAdder.after(Items.MAGMA_CUBE_SPAWN_EGG, CreativeModeTabs.SPAWN_EGGS, SMCommonConfig.MAULED.getSecond(), MAULED_SPAWN_EGG);
        tabAdder.after(Items.PILLAGER_SPAWN_EGG, CreativeModeTabs.SPAWN_EGGS, SMCommonConfig.PIRANHA.getSecond(), PIRANHA_SPAWN_EGG);

        tabAdder.after(Items.MILK_BUCKET, CreativeModeTabs.TOOLS_AND_UTILITIES, SMCommonConfig.AMBER_BLOCKS.getSecond(), MOLTEN_AMBER_BUCKET);
        tabAdder.after(Items.MILK_BUCKET, CreativeModeTabs.TOOLS_AND_UTILITIES, SMCommonConfig.LANTERNFISH.getSecond(), LANTERNFISH_BUCKET);
        tabAdder.after(Items.MILK_BUCKET, CreativeModeTabs.TOOLS_AND_UTILITIES, SMCommonConfig.PIRANHA.getSecond(), PIRANHA_BUCKET);

        tabAdder.after(Items.TRIDENT, CreativeModeTabs.COMBAT, SMCommonConfig.THROWING_KNIFE.getSecond(), THROWING_KNIFE);

        tabAdder.after(Items.BONE, CreativeModeTabs.INGREDIENTS, SMCommonConfig.PIRANHA.getSecond(), PIRANHA_TOOTH);

        tabAdder.after(Items.CHORUS_FRUIT, CreativeModeTabs.FOOD_AND_DRINKS, SMCommonConfig.GOURDS.getSecond(), MINIMU_SLICE, GIGANTO_SLICE, GOURD_STEW);
        tabAdder.after(Items.TORCHFLOWER_SEEDS, CreativeModeTabs.NATURAL_BLOCKS, SMCommonConfig.GOURDS.getSecond(), MINIMU_SEEDS, GIGANTO_SEEDS);
        tabAdder.after(Items.COD, CreativeModeTabs.FOOD_AND_DRINKS, SMCommonConfig.LANTERNFISH.getSecond(), LANTERNFISH, COOKED_LANTERNFISH);
        tabAdder.after(Items.COD, CreativeModeTabs.FOOD_AND_DRINKS, SMCommonConfig.PIRANHA.getSecond(), PIRANHA, COOKED_PIRANHA);
        tabAdder.after(Items.SPIDER_EYE, CreativeModeTabs.FOOD_AND_DRINKS, SMCommonConfig.BUG_MEAT.getSecond(), BUG_MEAT, COOKED_BUG_MEAT);

        tabAdder.add(CreativeModeTabs.NATURAL_BLOCKS, SMCommonConfig.GOURDS.getSecond(), GIGANTO_GOURD, CARVED_GIGANTO_GOURD, GIGANTO_GOURD_LANTERN, MINIMU_GOURD, CARVED_MINIMU_GOURD, MINIMU_GOURD_LANTERN);
        tabAdder.add(CreativeModeTabs.BUILDING_BLOCKS, SMCommonConfig.AMBER_BLOCKS.getSecond(), ROUGH_AMBER);
        REG_SETS.forEach(set -> set.addToTab(tabAdder));

        if (SMCommonConfig.isEnabled(SMCommonConfig.ARTIFACTS.getSecond())) {
            SMUtils.getAllModItems().stream().map(Supplier::get).map(Item::getDefaultInstance).forEach(i -> {
                if (!i.is(SMTags.Items.ARTIFACTS)) return;
                event.add(ARTIFACTS_TAB.getKey(), i);
            });
        }
    }

    public static void init() {
        RegHelper.addItemsToTabsRegistration(SMCreativeTabs::registerItemsToTabs);
    }
}
