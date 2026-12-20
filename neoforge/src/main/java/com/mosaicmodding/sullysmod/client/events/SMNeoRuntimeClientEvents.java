package com.mosaicmodding.sullysmod.client.events;

import com.mosaicmodding.sullysmod.registry.datapack.SMTags;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.GatherSkippedAttributeTooltipsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public class SMNeoRuntimeClientEvents {

    @SubscribeEvent
    static void onItemTooltip(ItemTooltipEvent event) {
        if (event.getEntity() != null) {
            SMClientEventHandler.onItemTooltip(event.getItemStack(), event.getContext(), event.getFlags(), event.getToolTip());
        }
    }

    @SubscribeEvent
    static void gatherAttributeTooltipsToSkip(GatherSkippedAttributeTooltipsEvent event) {
        if (event.getStack().is(SMTags.Items.HIDE_ATTRIBUTE_TOOLTIP)) {
            event.setSkipAll(true);
        }
    }

    @SubscribeEvent
    static void onClientTickPost(ClientTickEvent.Post event) {
        SMClientEventHandler.onClientTickPost(Minecraft.getInstance());
    }
}
