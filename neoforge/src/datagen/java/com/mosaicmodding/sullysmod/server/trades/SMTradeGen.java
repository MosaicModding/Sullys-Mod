package com.mosaicmodding.sullysmod.server.trades;

import com.mosaicmodding.sullysmod.core.config.SMCommonConfig;
import com.mosaicmodding.sullysmod.registry.SMArtifacts;
import com.mosaicmodding.sullysmod.server.fabricated_conditions.DatagenConfigFlagCondition;
import net.mehvahdjukaar.moonlight.api.trades.SimpleItemListing;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;

import java.util.concurrent.CompletableFuture;

public class SMTradeGen extends VillagerTradeDataProvider {

    public SMTradeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        SMArtifacts.TRADES.forEach((item, sellPrice) -> {
            var trade = new SimpleItemListing(new ItemCost(item.get()), new ItemStack(Items.EMERALD, sellPrice), 3, 15, 1.0F);
            var tradeName = Utils.getID(item.get()).getPath();
            addTradeWandering(tradeName, trade, new DatagenConfigFlagCondition(SMCommonConfig.ARTIFACTS.getSecond()));
        });
    }
}
