package com.mosaicmodding.sullysmod.server.loot;

import com.mosaicmodding.sullysmod.core.SMUtils;
import com.mosaicmodding.sullysmod.registry.SMItems;
import dev.uraneptus.chromatica_loot.provider.ChromaticaBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import static com.mosaicmodding.sullysmod.registry.block.SMBlocks.*;

public class SMBlockLoot extends ChromaticaBlockLootSubProvider {

    protected SMBlockLoot(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected List<Supplier<Block>> modBlockEntries() {
        return SMUtils.getAllModBlocks();
    }

    @Override
    protected void generate() {
        this.dropOther(AMBER.get(), ROUGH_AMBER.get());
        this.dropOther(AMBER_SOLID.get(), ROUGH_AMBER.get());
        this.dropOther(AMBER_CAULDRON.get(), Blocks.CAULDRON);
        this.dropOther(GIGANTO_GOURD_CROP.get(), SMItems.GIGANTO_SEEDS.get());
        this.dropOther(MINIMU_GOURD_CROP.get(), SMItems.MINIMU_SEEDS.get());

        this.addLootFromBlockProperties();
    }
}
