package com.mosaicmodding.sullysmod.client.rendering.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mosaicmodding.sullysmod.client.model.entity.PiranhaModel;
import com.mosaicmodding.sullysmod.content.piranha.PiranhaEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;

public class PiranhaRenderer<E extends PiranhaEntity> extends MobRenderer<E, PiranhaModel<E>> {
    private static final ResourceLocation TEXTURE = path("textures/entity/piranha/piranha.png");

    public PiranhaRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new PiranhaModel<>(pContext.bakeLayer(PiranhaModel.LAYER_LOCATION)), 0.3F);
    }

    @Override
    protected void setupRotations(E entity, PoseStack poseStack, float bob, float yBodyRot, float partialTick, float scale) {
        super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale);
        float f = 4.3F * Mth.sin(0.6F * partialTick);
        poseStack.mulPose(Axis.YP.rotationDegrees(f));
        if (!entity.isInWater() && !entity.getLeaping()) {
            poseStack.translate(0.1F, 0.1F, -0.1F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
        }

    }

    @Override
    public ResourceLocation getTextureLocation(E entity) {
        return TEXTURE;
    }
}
