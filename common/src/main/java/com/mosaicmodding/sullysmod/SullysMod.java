package com.mosaicmodding.sullysmod;

import com.mosaicmodding.sullysmod.client.SullysModClient;
import com.mosaicmodding.sullysmod.core.config.SMCommonConfig;
import com.mosaicmodding.sullysmod.core.constants.SMTextDefinitions;
import com.mosaicmodding.sullysmod.platform.SMPlatHelper;
import com.mosaicmodding.sullysmod.registry.*;
import com.mosaicmodding.sullysmod.registry.block.SMBlockEntityTypes;
import com.mosaicmodding.sullysmod.registry.block.SMBlocks;
import com.mosaicmodding.sullysmod.registry.entity.SMEntityAttachments;
import com.mosaicmodding.sullysmod.registry.entity.SMEntityTypes;
import com.mosaicmodding.sullysmod.registry.sound.SMSoundEvents;
import com.mosaicmodding.sullysmod.registry.worldgen.SMTreeDecoratorTypes;
import com.mosaicmodding.sullysmod.registry.worldgen.SMWorldgenFeatures;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ServiceLoader;

public class SullysMod {
    public static final String ID = "sullysmod";
    public static final String NAME = "Sully's Mod";
    public static final Logger LOG = LoggerFactory.getLogger(SullysMod.NAME);
    public static final SMPlatHelper PLAT_HELPER = load(SMPlatHelper.class);

    public static void init() {
        SMCommonConfig.init();
        SMTextDefinitions.init();

        SMItems.init();
        SMBlocks.init();
        SMArtifacts.init();
        SMArmorMaterials.init();
        SMBlockEntityTypes.init();
        SMEntityAttachments.init();
        SMEntityTypes.init();
        SMSoundEvents.init();
        SMCreativeTabs.init();
        SMMobEffects.init();
        SMParticleTypes.init();
        SMTreeDecoratorTypes.init();
        SMWorldgenFeatures.init();
        SMLootItemConditionTypes.init();
        SMPotions.init();

        PlatHelper.getPhysicalSide().ifClient(SullysModClient::init);
    }

    public static <T> T load(Class<T> clazz) {
        final T loadedService = ServiceLoader.load(clazz).findFirst().orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
        LOG.debug("Loaded {} for service {}", loadedService, clazz);
        return loadedService;
    }
}
