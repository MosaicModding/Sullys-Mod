package com.mosaicmodding.sullysmod.registry;

import com.mosaicmodding.sullysmod.content.amber.AmberBlobFeature;
import com.mosaicmodding.sullysmod.content.amber.ArtifactGravelFeature;
import com.mosaicmodding.sullysmod.content.petrified.PetrifiedTreeConfig;
import com.mosaicmodding.sullysmod.content.petrified.PetrifiedTreeFeature;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;

public class SMWorldgenFeatures {

    public static final RegSupplier<PetrifiedTreeFeature> PETRIFIED_TREE = RegHelper.registerFeature(path("petrified_tree"), () -> new PetrifiedTreeFeature(PetrifiedTreeConfig.CODEC));
    public static final RegSupplier<AmberBlobFeature> AMBER_BLOB = RegHelper.registerFeature(path("amber_blob"), AmberBlobFeature::new);
    public static final RegSupplier<ArtifactGravelFeature> ARTIFACT_GRAVEL = RegHelper.registerFeature(path("artifact_gravel"), () -> new ArtifactGravelFeature(SimpleBlockConfiguration.CODEC));

    public static void init() {

    }
}
