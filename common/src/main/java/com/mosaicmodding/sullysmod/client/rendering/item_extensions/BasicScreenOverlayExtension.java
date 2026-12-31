package com.mosaicmodding.sullysmod.client.rendering.item_extensions;

import com.mosaicmodding.sullysmod.client.SMClientHelper;
import net.mehvahdjukaar.moonlight.api.client.ItemRenderExtension;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class BasicScreenOverlayExtension implements ItemRenderExtension {

    private final ResourceLocation texture;

    public BasicScreenOverlayExtension(ResourceLocation texture) {
        this.texture = texture;
    }

    @Override
    public void renderHelmetOverlay(ItemStack stack, Player player, GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        SMClientHelper.renderTextureOverlay(guiGraphics, this.texture, 1.0F);
    }
}
