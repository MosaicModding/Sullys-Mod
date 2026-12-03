package com.mosaicmodding.sullysmod.core.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mosaicmodding.sullysmod.core.config.SMCommonConfig;
import com.mosaicmodding.sullysmod.registry.SMLootItemConditionTypes;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

/**
 * Similar to the loader specific ConfigFlagCondition classes but as a LootItemCondition.
 * It simply checks if a specific config value is enabled.
 */
public record ConfigFlagLootItemCondition(String feature) implements LootItemCondition {
    public static final MapCodec<ConfigFlagLootItemCondition> CODEC = RecordCodecBuilder.mapCodec(
            builder -> builder.group(
                    Codec.STRING.fieldOf("feature").forGetter(ConfigFlagLootItemCondition::feature)
            ).apply(builder, ConfigFlagLootItemCondition::new));

    @Override
    public LootItemConditionType getType() {
        return SMLootItemConditionTypes.CONFIG_FLAG_LOOT_CONDITION.get();
    }

    @Override
    public boolean test(LootContext lootContext) {
        return SMCommonConfig.isEnabled(feature);
    }

    public static LootItemCondition.Builder isEnabled(String feature) {
        return () -> new ConfigFlagLootItemCondition(feature);
    }

}
