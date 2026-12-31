package com.mosaicmodding.sullysmod.client.rendering.entity;

import com.mosaicmodding.sullysmod.client.model.entity.BoulderingZombieModel;
import com.mosaicmodding.sullysmod.content.undead_variants.BoulderingZombieEntity;
import com.mosaicmodding.sullysmod.core.constants.SMTextureDefinitions;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

public class BoulderingZombieRenderer<E extends BoulderingZombieEntity> extends HumanoidMobRenderer<E, BoulderingZombieModel<E>> {

    public BoulderingZombieRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new BoulderingZombieModel<>(pContext.bakeLayer(BoulderingZombieModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, new BoulderingZombieModel<>(pContext.bakeLayer(BoulderingZombieModel.INNER_ARMOR)), new BoulderingZombieModel<>(pContext.bakeLayer(BoulderingZombieModel.OUTER_ARMOR)), pContext.getModelManager()));
    }

    @Override
    public ResourceLocation getTextureLocation(E pEntity) {
        return SMTextureDefinitions.BOULDERING_ZOMBIE;
    }

    @Override
    protected boolean isShaking(E pEntity) {
        return super.isShaking(pEntity) || pEntity.isUnderWaterConverting();
    }
}
