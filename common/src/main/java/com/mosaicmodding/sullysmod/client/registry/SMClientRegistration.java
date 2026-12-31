package com.mosaicmodding.sullysmod.client.registry;

import com.mosaicmodding.sullysmod.client.model.MinersHelmetModel;
import com.mosaicmodding.sullysmod.client.model.entity.*;
import com.mosaicmodding.sullysmod.client.particle.AmberParticle;
import com.mosaicmodding.sullysmod.client.particle.BlotEyesParticle;
import com.mosaicmodding.sullysmod.client.particle.RicochetParticle;
import com.mosaicmodding.sullysmod.client.rendering.blockentity.AmberBER;
import com.mosaicmodding.sullysmod.client.rendering.entity.BoulderingZombieRenderer;
import com.mosaicmodding.sullysmod.client.rendering.entity.LanternfishRenderer;
import com.mosaicmodding.sullysmod.client.rendering.entity.MauledRenderer;
import com.mosaicmodding.sullysmod.client.rendering.entity.PiranhaRenderer;
import com.mosaicmodding.sullysmod.client.rendering.item_extensions.BasicScreenOverlayExtension;
import com.mosaicmodding.sullysmod.client.rendering.item_extensions.MinersHelmetExtension;
import com.mosaicmodding.sullysmod.core.constants.SMTextureDefinitions;
import com.mosaicmodding.sullysmod.registry.SMArtifacts;
import com.mosaicmodding.sullysmod.registry.SMParticleTypes;
import com.mosaicmodding.sullysmod.registry.block.SMBlockEntityTypes;
import com.mosaicmodding.sullysmod.registry.block.SMBlocks;
import com.mosaicmodding.sullysmod.registry.entity.SMEntityTypes;
import net.mehvahdjukaar.moonlight.api.misc.EventCalled;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;

public class SMClientRegistration {
    public static final CubeDeformation OUTER_ARMOR_DEFORMATION = new CubeDeformation(1.0F);
    public static final CubeDeformation INNER_ARMOR_DEFORMATION = new CubeDeformation(0.5F);

    @EventCalled
    private static void registerModelLayers(ClientHelper.ModelLayerEvent event) {
        LayerDefinition OUTER_ARMOR_LAYER = LayerDefinition.create(HumanoidArmorModel.createBodyLayer(OUTER_ARMOR_DEFORMATION), 64, 32);
        LayerDefinition INNER_ARMOR_LAYER = LayerDefinition.create(HumanoidArmorModel.createBodyLayer(INNER_ARMOR_DEFORMATION), 64, 32);

        event.register(BoulderingZombieModel.LAYER_LOCATION, BoulderingZombieModel::createBodyLayer);
        event.register(BoulderingZombieModel.INNER_ARMOR, () -> INNER_ARMOR_LAYER);
        event.register(BoulderingZombieModel.OUTER_ARMOR, () -> OUTER_ARMOR_LAYER);
        event.register(LanternfishModel.LAYER_LOCATION, LanternfishModel::createBodyLayer);
        event.register(MinersHelmetModel.LAYER_LOCATION, MinersHelmetModel::createBodyLayer);

        event.register(MauledModel.MAIN_LAYER, MauledModel::createBodyLayer);
        event.register(MauledModel.INNER_ARMOR, () -> MauledModel.INNER_ARMOR_DEF_M);
        event.register(MauledModel.OUTER_ARMOR, () -> MauledModel.OUTER_ARMOR_DEF_M);

        event.register(PiranhaModel.LAYER_LOCATION, PiranhaModel::createBodyLayer);
    }

    @EventCalled
    private static void registerEntityRenderers(ClientHelper.EntityRendererEvent event) {
        event.register(SMEntityTypes.BOULDERING_ZOMBIE.get(), BoulderingZombieRenderer::new);
        event.register(SMEntityTypes.LANTERNFISH.get(), LanternfishRenderer::new);
        event.register(SMEntityTypes.MAULED.get(), MauledRenderer::new);
        event.register(SMEntityTypes.PIRANHA.get(), PiranhaRenderer::new);
        event.register(SMEntityTypes.THROWN_THROWING_KNIFE.get(), ThrownThrowingKnifeRenderer::new);
    }

    @EventCalled
    private static void registerBlockEntityRenderers(ClientHelper.BlockEntityRendererEvent event) {
        event.register(SMBlockEntityTypes.AMBER.get(), AmberBER::new);
    }

    @EventCalled
    private static void registerParticleProvider(ClientHelper.ParticleEvent event) {
        event.register(SMParticleTypes.RICOCHET.get(), RicochetParticle.RicochetParticleProvider::new);
        event.register(SMParticleTypes.BLOT_EYES.get(), BlotEyesParticle.BlotEyesParticleProvider::new);
        event.register(SMParticleTypes.AMBER_DRIPPING.get(), AmberParticle.AmberHangParticleProvider::new);
        event.register(SMParticleTypes.AMBER_FALL.get(), AmberParticle.AmberFallParticleProvider::new);
        event.register(SMParticleTypes.AMBER_LAND.get(), AmberParticle.AmberLandedParticleProvider::new);
    }

    @EventCalled
    private static void registerItemRenderExtensions(ClientHelper.ItemRendererEvent event) {
        event.register(SMArtifacts.MINERS_HELMET.get(), new MinersHelmetExtension());
        event.register(SMArtifacts.SMALL_DENTED_HELMET.get(), new BasicScreenOverlayExtension(SMTextureDefinitions.SMALL_DENTED_HELMET_OVERLAY));
        event.register(SMBlocks.CARVED_GIGANTO_GOURD.get(), new BasicScreenOverlayExtension(SMTextureDefinitions.GIGANTO_GOURD_OVERLAY));
        event.register(SMBlocks.CARVED_MINIMU_GOURD.get(), new BasicScreenOverlayExtension(SMTextureDefinitions.MINIMU_GOURD_OVERLAY));
    }

    public static void init() {
        ClientHelper.addModelLayerRegistration(SMClientRegistration::registerModelLayers);
        ClientHelper.addEntityRenderersRegistration(SMClientRegistration::registerEntityRenderers);
        ClientHelper.addBlockEntityRenderersRegistration(SMClientRegistration::registerBlockEntityRenderers);
        ClientHelper.addEntityLayersRegistration(new SMEntityLayers());
        ClientHelper.addParticleRegistration(SMClientRegistration::registerParticleProvider);
        ClientHelper.addItemRenderersRegistration(SMClientRegistration::registerItemRenderExtensions);
    }

}
