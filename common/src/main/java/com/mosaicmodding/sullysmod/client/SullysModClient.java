package com.mosaicmodding.sullysmod.client;

import com.mosaicmodding.sullysmod.client.registry.SMClientRegistration;
import com.mosaicmodding.sullysmod.core.config.SMClientConfig;
import net.mehvahdjukaar.moonlight.api.client.gui.ModCatalogAPI;

public class SullysModClient {

    public static void init() {
        SMClientConfig.init();
        SMClientRegistration.init();
        ModCatalogAPI.register(SullysModCatalog.INSTANCE);
    }
}
