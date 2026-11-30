package com.mosaicmodding.sullysmod.client.events;

import com.mosaicmodding.sullysmod.content.artifacts.ArtifactHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class SMClientEventHandler {

    public static void onItemTooltip(ItemStack itemStack, Item.TooltipContext tooltipContext, TooltipFlag tooltipFlag, List<Component> components) {
        ArtifactHandler.addArtifactDescription(itemStack, tooltipContext, tooltipFlag, components);
    }
}
