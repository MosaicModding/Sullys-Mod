package com.mosaicmodding.sullysmod.client.rendering.entity;

import com.mosaicmodding.sullysmod.client.model.entity.MauledArmorModel;
import com.mosaicmodding.sullysmod.client.model.entity.MauledModel;
import com.mosaicmodding.sullysmod.content.undead_variants.MauledEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;

public class MauledRenderer<E extends MauledEntity> extends HumanoidMobRenderer<E, MauledModel<E>> {
    private static final ResourceLocation TEXTURE = path("textures/entity/mauled/mauled_skin.png");
    private static final ResourceLocation TEXTURE_SKINLESS = path("textures/entity/mauled/mauled_skinless.png");

    public MauledRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new MauledModel<>(pContext.bakeLayer(MauledModel.MAIN_LAYER)), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this,
                new MauledArmorModel<>(pContext.bakeLayer(MauledModel.INNER_ARMOR)),
                new MauledArmorModel<>(pContext.bakeLayer(MauledModel.OUTER_ARMOR)), pContext.getModelManager())
        );
    }

    @Override
    public ResourceLocation getTextureLocation(E pEntity) {
        return pEntity.isSkinless() ? TEXTURE_SKINLESS : TEXTURE;
    }

    @Override
    protected boolean isShaking(E pEntity) {
        return pEntity.isShaking();
    }
}
