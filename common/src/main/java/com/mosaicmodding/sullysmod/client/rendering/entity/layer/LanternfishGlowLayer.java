package com.mosaicmodding.sullysmod.client.rendering.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mosaicmodding.sullysmod.client.model.entity.LanternfishModel;
import com.mosaicmodding.sullysmod.content.lanternfish.LanternfishEntity;
import com.mosaicmodding.sullysmod.core.constants.SMTextureDefinitions;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class LanternfishGlowLayer <E extends LanternfishEntity> extends RenderLayer<E, LanternfishModel<E>> {

    public LanternfishGlowLayer(RenderLayerParent<E, LanternfishModel<E>> entityRenderer) {
        super(entityRenderer);
    }

    @Override
    public void render(PoseStack pMatrixStack, MultiBufferSource pBuffer, int pPackedLight, E pLivingEntity, float pLimbSwing, float pLimbSwingAmount, float pPartialTicks, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
        if (pLivingEntity.renderGlow()) {
            RenderType renderType = RenderType.eyes(SMTextureDefinitions.LANTERNFISH_GLOW_LAYER);
            VertexConsumer vertexconsumer = pBuffer.getBuffer(renderType);
            this.getParentModel().renderToBuffer(pMatrixStack, vertexconsumer, pPackedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFF);
        }
    }
}
