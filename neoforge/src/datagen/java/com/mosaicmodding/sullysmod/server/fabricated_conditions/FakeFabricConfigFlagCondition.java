package com.mosaicmodding.sullysmod.server.fabricated_conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.uraneptus.chromatica_fabricated_conditions.fake_fabric.FakeFabricCondition;

//Never use this! It's only used for converting the neo condition to fabric.
//Use DatagenConfigFlagCondition instead
public record FakeFabricConfigFlagCondition(String feature) implements FakeFabricCondition {
    public static final MapCodec<FakeFabricConfigFlagCondition> CODEC = RecordCodecBuilder.mapCodec(
            builder -> builder.group(
                    Codec.STRING.fieldOf("feature").forGetter(FakeFabricConfigFlagCondition::feature)
            ).apply(builder, FakeFabricConfigFlagCondition::new));

    @Override
    public MapCodec<? extends FakeFabricCondition> codec() {
        return CODEC;
    }
}
