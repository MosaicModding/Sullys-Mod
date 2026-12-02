package com.mosaicmodding.sullysmod.server.trades;

import com.mojang.serialization.Codec;
import com.mosaicmodding.sullysmod.core.config.SMCommonConfig;
import com.mosaicmodding.sullysmod.registry.SMArtifacts;
import com.mosaicmodding.sullysmod.server.fabricated_conditions.DatagenConfigFlagCondition;
import net.mehvahdjukaar.moonlight.api.trades.ModItemListing;
import net.mehvahdjukaar.moonlight.api.trades.SimpleItemListing;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.WithConditions;

import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;

// Custom data provider for moonlight's data driven villager trades.
// Can def be improved & extended in the future
public abstract class VillagerTradeDataProvider implements DataProvider {
    protected final CompletableFuture<HolderLookup.Provider> lookupProvider;
    protected final PackOutput.PathProvider pathProvider;
    private final Map<ResourceLocation, WithConditions<ModItemListing>> TRADES = new HashMap<>();

    public VillagerTradeDataProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        this.lookupProvider = registries;
        this.pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "moonlight/villager_trade");
    }

    public void addTradeWandering(String tradeName, ModItemListing trade, ICondition... conditions) {
        addTrade(ResourceLocation.withDefaultNamespace("wandering_trader"), tradeName, trade, conditions);
    }

    public void addTrade(ResourceLocation profession, String tradeName, ModItemListing trade, ICondition... conditions) {
        TRADES.put(profession.withSuffix("/" + tradeName), new WithConditions<>(trade, conditions));
    }

    protected abstract void gather(HolderLookup.Provider provider);

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return this.lookupProvider.thenCompose(provider -> {
            gather(provider);

            return CompletableFuture.allOf(TRADES.entrySet().stream().map(entry -> {
                var location = entry.getKey();
                final Path path = this.pathProvider.json(location);
                return generate(path, cache, provider, entry.getValue());
            }).toArray(CompletableFuture[]::new));
        });
    }

    private CompletableFuture<?> generate(Path out, CachedOutput cache, HolderLookup.Provider provider, WithConditions<ModItemListing> value) {
        final Codec<Optional<WithConditions<ModItemListing>>> withConditionsCodec = ConditionalOps.createConditionalCodecWithConditions(ModItemListing.CODEC);
        return DataProvider.saveStable(cache, provider, withConditionsCodec, Optional.of(value), out);
    }

    @Override
    public String getName() {
        return "Villager Trade Generation";
    }
}
