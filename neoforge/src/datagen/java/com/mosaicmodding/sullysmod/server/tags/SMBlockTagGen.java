package com.mosaicmodding.sullysmod.server.tags;

import com.mosaicmodding.sullysmod.SullysMod;
import com.mosaicmodding.sullysmod.core.SMUtils;
import com.mosaicmodding.sullysmod.registry.datapack.SMTags;
import dev.uraneptus.chromatica_tag.provider.ChromaticaBlockTagsSystem;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.concurrent.CompletableFuture;

@SuppressWarnings("unchecked")
public class SMBlockTagGen extends ChromaticaBlockTagsSystem {
    public SMBlockTagGen(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, SullysMod.ID, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Sully's Mod Block Tags";
    }

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {
        var blocks = new HashSet<>(SMUtils.getAllModBlocks());

        tag(SMTags.Blocks.MELTS_AMBER).add(
                Blocks.TORCH,
                Blocks.WALL_TORCH,
                Blocks.SOUL_TORCH,
                Blocks.SOUL_WALL_TORCH,
                Blocks.FIRE,
                Blocks.SOUL_FIRE,
                Blocks.LANTERN,
                Blocks.SOUL_LANTERN,
                Blocks.LAVA,
                Blocks.LAVA_CAULDRON,
                Blocks.CAMPFIRE,
                Blocks.SOUL_CAMPFIRE,
                Blocks.COPPER_BULB,
                Blocks.FURNACE,
                Blocks.BLAST_FURNACE,
                Blocks.SMOKER,
                Blocks.MAGMA_BLOCK,
                Blocks.OCHRE_FROGLIGHT,
                Blocks.PEARLESCENT_FROGLIGHT,
                Blocks.VERDANT_FROGLIGHT,
                Blocks.JACK_O_LANTERN
        ).addTags(BlockTags.CANDLES, BlockTags.CANDLE_CAKES);

        tag(BlockTags.MINEABLE_WITH_AXE).remove(SMTags.Blocks.IS_PETRIFIED); //TODO look for a way to do this on fabric

        tag(SMTags.Blocks.GOURD_GROWS_ON).add(
                Blocks.NETHERRACK,
                Blocks.WARPED_NYLIUM,
                Blocks.CRIMSON_NYLIUM
        );

        addTagsFromBlockProperties(blocks);
    }
}
