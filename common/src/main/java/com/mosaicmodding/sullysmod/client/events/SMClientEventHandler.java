package com.mosaicmodding.sullysmod.client.events;

import com.mosaicmodding.sullysmod.content.artifacts.ArtifactHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class SMClientEventHandler {

    public static void onItemTooltip(ItemStack itemStack, Item.TooltipContext tooltipContext, TooltipFlag tooltipFlag, List<Component> components) {
        ArtifactHandler.Client.addArtifactDescription(itemStack, tooltipContext, tooltipFlag, components);
    }

    public static void onClientTickPost(Minecraft mc) {
        ArtifactHandler.Client.handleStoneMaskShader(mc);
    }
}
