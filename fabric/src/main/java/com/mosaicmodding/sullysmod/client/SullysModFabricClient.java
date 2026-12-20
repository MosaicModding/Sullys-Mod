package com.mosaicmodding.sullysmod.client;

import com.mosaicmodding.sullysmod.client.events.SMClientEventHandler;
import com.mosaicmodding.sullysmod.core.SMUtils;
import dev.uraneptus.chromatica.ChromaticaBlockProperties;
import dev.uraneptus.chromatica.api.ChromaticaFabricClientUtil;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;

public class SullysModFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ItemTooltipCallback.EVENT.register(SMClientEventHandler::onItemTooltip);
        ClientTickEvents.END_CLIENT_TICK.register(SMClientEventHandler::onClientTickPost);
        defineBlockRenderTypes();
    }

    //TODO for some reason this only works sometimes... Maybe thread problem?
    private static void defineBlockRenderTypes() {
        for (var block : SMUtils.getAllModBlocks()) {
            if (block.get().properties() instanceof ChromaticaBlockProperties properties) {
                if (properties.blockRenderType == null || properties.blockRenderType.equals(ChromaticaBlockProperties.BlockRenderType.SOLID)) continue;
                var renderType = ChromaticaFabricClientUtil.parseRenderType(properties.blockRenderType);
                BlockRenderLayerMap.INSTANCE.putBlock(block.get(), renderType);
            }
        }
    }
}
