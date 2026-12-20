package com.mosaicmodding.sullysmod.server.loot;

import com.mosaicmodding.sullysmod.core.config.SMCommonConfig;
import com.mosaicmodding.sullysmod.core.loot.ConfigFlagLootItemCondition;
import com.mosaicmodding.sullysmod.registry.SMItems;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SMCommonLootConditions {
    //Features
    static final LootItemCondition.Builder ARTIFACT_ENABLED = ConfigFlagLootItemCondition.isEnabled(SMCommonConfig.ARTIFACTS.getSecond());


    //Locations
    public static final LootItemCondition.Builder ON_LANTERNFISH_HEIGHT = LocationCheck.checkLocation(LocationPredicate.Builder.location()
            .setY(MinMaxBounds.Doubles.between(-57.0D, 16.0D)));
    public static final LootItemCondition.Builder IS_DEEPSLATE_CAVE = LocationCheck.checkLocation(LocationPredicate.Builder.location()
            .setY(MinMaxBounds.Doubles.between(-59.0D, 0.0D)));
    public static final LootItemCondition.Builder IS_NORMAL_CAVE = LocationCheck.checkLocation(LocationPredicate.Builder.location()
            .setY(MinMaxBounds.Doubles.between(1.0D, 140.0D)));

    public static LootItemCondition.Builder belowY(double y) {
        return LocationCheck.checkLocation(LocationPredicate.Builder.location().setY(MinMaxBounds.Doubles.between(-59.0D, y)));
    }

    public static LootItemCondition.Builder getPiranhaBiomes(HolderLookup.RegistryLookup<Biome> lookup) {
        return biomeConditionCheck(lookup, Biomes.MANGROVE_SWAMP).or(isJungle(lookup));
    }

    public static LootItemCondition.Builder isJungle(HolderLookup.RegistryLookup<Biome> lookup) {
        return biomeConditionCheck(lookup, Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE);
    }

    public static LootItemCondition.Builder isSwamp(HolderLookup.RegistryLookup<Biome> lookup) {
        return biomeConditionCheck(lookup, Biomes.SWAMP, Biomes.MANGROVE_SWAMP);
    }

    public static LootItemCondition.Builder isSnowy(HolderLookup.RegistryLookup<Biome> lookup) {
        return biomeConditionCheck(lookup,
                Biomes.SNOWY_BEACH,
                Biomes.SNOWY_PLAINS,
                Biomes.SNOWY_SLOPES,
                Biomes.SNOWY_TAIGA,
                Biomes.FROZEN_PEAKS,
                Biomes.JAGGED_PEAKS,
                Biomes.ICE_SPIKES,
                Biomes.FROZEN_OCEAN,
                Biomes.FROZEN_RIVER,
                Biomes.GROVE
        );
    }

    public static LootItemCondition.Builder isForrest(HolderLookup.RegistryLookup<Biome> lookup) {
        return biomeConditionCheck(lookup,
                Biomes.FOREST,
                Biomes.FLOWER_FOREST,
                Biomes.BIRCH_FOREST,
                Biomes.DARK_FOREST,
                Biomes.OLD_GROWTH_BIRCH_FOREST,
                Biomes.WINDSWEPT_FOREST
        );
    }

    public static LootItemCondition.Builder isMountain(HolderLookup.RegistryLookup<Biome> lookup) {
        return biomeConditionCheck(lookup,
                Biomes.MEADOW,
                Biomes.FROZEN_PEAKS,
                Biomes.JAGGED_PEAKS,
                Biomes.STONY_PEAKS,
                Biomes.SNOWY_SLOPES,
                Biomes.CHERRY_GROVE
        );
    }

    @SafeVarargs
    public static LootItemCondition.Builder biomeConditionCheck(HolderLookup.RegistryLookup<Biome> lookup, ResourceKey<Biome>... biomes) {
        var list = Arrays.stream(biomes).map(lookup::getOrThrow).toList();
        return LocationCheck.checkLocation(LocationPredicate.Builder.location().setBiomes(HolderSet.direct(list)));
    }

    public static LootPool.Builder createBugMeatPool(String name, float pChance, HolderLookup.Provider registries) {
        return LootPool.lootPool().name(name).setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(SMItems.BUG_MEAT.get()).when(ConfigFlagLootItemCondition.isEnabled(SMCommonConfig.BUG_MEAT.getSecond()))
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(registries, pChance, 1.2F)));
    }
}
