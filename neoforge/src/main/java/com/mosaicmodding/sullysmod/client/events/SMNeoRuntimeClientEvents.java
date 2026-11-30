package com.mosaicmodding.sullysmod.client.events;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public class SMNeoRuntimeClientEvents {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (event.getEntity() != null) {
            SMClientEventHandler.onItemTooltip(event.getItemStack(), event.getContext(), event.getFlags(), event.getToolTip());
        }
    }
}
