package com.mosaicmodding.sullysmod.client.rendering.item_extensions;

import com.mosaicmodding.sullysmod.client.SMClientHelper;
import net.mehvahdjukaar.moonlight.api.client.ItemRenderExtension;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;

public class CarvedGourdExtension implements ItemRenderExtension {

    private final String gourdName;

    public CarvedGourdExtension(String gourdName) {
        this.gourdName = gourdName;
    }

    @Override
    public void renderHelmetOverlay(ItemStack stack, Player player, GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        SMClientHelper.renderTextureOverlay(guiGraphics, path("textures/misc/" + this.gourdName + "_overlay.png"), 1.0F);
    }
}
