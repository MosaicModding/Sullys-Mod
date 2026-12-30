package com.mosaicmodding.sullysmod.client.events;

import com.mosaicmodding.sullysmod.content.artifacts.ArtifactFeatureHandler;
import com.mosaicmodding.sullysmod.content.piranha.PiranhaFeatureHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class SMClientEventHandler {

    public static void onItemTooltip(ItemStack itemStack, Item.TooltipContext tooltipContext, TooltipFlag tooltipFlag, List<Component> components) {
        ArtifactFeatureHandler.Client.addArtifactDescription(itemStack, components);
        PiranhaFeatureHandler.Client.addArtifactDescription(itemStack, components);
    }

    public static void onClientTickPost(Minecraft mc) {
        ArtifactFeatureHandler.Client.handleStoneMaskShader(mc);
    }
}
