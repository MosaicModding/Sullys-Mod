package com.mosaicmodding.sullysmod.client.model.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mosaicmodding.sullysmod.content.piranha.ThrownThrowingKnifeEntity;
import com.mosaicmodding.sullysmod.mixin.accessors.AbstractArrowAccessor;
import com.mosaicmodding.sullysmod.registry.SMTags;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class ThrownThrowingKnifeRenderer extends EntityRenderer<ThrownThrowingKnifeEntity> {
    private final ItemRenderer itemRenderer;

    public ThrownThrowingKnifeRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
        this.itemRenderer = pContext.getItemRenderer();
    }

    public void render(ThrownThrowingKnifeEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        final var lastState = ((AbstractArrowAccessor) entity).getLastState();
        boolean isJadeBlock = lastState != null && lastState.is(SMTags.Blocks.PROJECTILES_BOUNCE_ON);
        ItemStack itemstack = entity.getPickupItemStackOrigin();
        BakedModel bakedmodel = this.itemRenderer.getModel(itemstack, entity.level(), null, entity.getId());

        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, entity.yRotO, entity.getYRot()) - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTick, entity.xRotO, entity.getXRot()) - 130.0F));

        if (!entity.isInGround() || isJadeBlock) {
            float time = entity.tickCount + partialTick;
            poseStack.mulPose(Axis.ZN.rotationDegrees(time * 50F));
        }

        this.itemRenderer.render(itemstack, ItemDisplayContext.FIXED, false, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY, bakedmodel);

        poseStack.popPose();
        super.render(entity, yaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(ThrownThrowingKnifeEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
