package com.mosaicmodding.sullysmod.server.fabricated_conditions;

import com.mosaicmodding.sullysmod.SullysMod;
import dev.uraneptus.chromatica_fabricated_conditions.api.FabricatedConditionsAPI;

public class FabricatedConditionRegistry {
    public static final FabricatedConditionsAPI API = new FabricatedConditionsAPI(SullysMod.ID);

    static {
        API.registerFakeConditions("config", () -> DatagenConfigFlagCondition.CODEC, () -> FakeFabricConfigFlagCondition.CODEC);
    }
}
