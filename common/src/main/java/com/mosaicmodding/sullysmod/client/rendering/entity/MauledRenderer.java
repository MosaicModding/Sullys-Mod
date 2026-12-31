package com.mosaicmodding.sullysmod.client.rendering.entity;

import com.mosaicmodding.sullysmod.client.model.entity.MauledArmorModel;
import com.mosaicmodding.sullysmod.client.model.entity.MauledModel;
import com.mosaicmodding.sullysmod.content.undead_variants.MauledEntity;
import com.mosaicmodding.sullysmod.core.constants.SMTextureDefinitions;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

public class MauledRenderer<E extends MauledEntity> extends HumanoidMobRenderer<E, MauledModel<E>> {

    public MauledRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new MauledModel<>(pContext.bakeLayer(MauledModel.MAIN_LAYER)), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this,
                new MauledArmorModel<>(pContext.bakeLayer(MauledModel.INNER_ARMOR)),
                new MauledArmorModel<>(pContext.bakeLayer(MauledModel.OUTER_ARMOR)), pContext.getModelManager())
        );
    }

    @Override
    public ResourceLocation getTextureLocation(E pEntity) {
        return pEntity.isSkinless() ? SMTextureDefinitions.MAULED_SKINLESS : SMTextureDefinitions.MAULED;
    }

    @Override
    protected boolean isShaking(E pEntity) {
        return pEntity.isShaking();
    }
}
