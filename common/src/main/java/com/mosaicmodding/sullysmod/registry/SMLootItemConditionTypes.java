package com.mosaicmodding.sullysmod.registry;

import com.mosaicmodding.sullysmod.core.loot.ConfigFlagLootItemCondition;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;

public class SMLootItemConditionTypes {

    public static final RegSupplier<LootItemConditionType> CONFIG_FLAG_LOOT_CONDITION = RegHelper.registerLootCondition(path("config_flag_loot_condition"), () -> ConfigFlagLootItemCondition.CODEC);

    public static void init() {

    }
}
