package com.mosaicmodding.sullysmod.registry.registry_set.system;

import com.mosaicmodding.sullysmod.registry.registry_set.context.RegContext;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.minecraft.world.level.block.Block;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Optional;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;

public abstract class AbstractOptionalBlockRegSet<T extends RegContext> extends AbstractBlockRegSet<T> {

    public AbstractOptionalBlockRegSet(String id, String feature, T regContext) {
        super(id, feature, regContext);
    }

    protected void registerWithItem(BlockPart part, BlockRegDescriptor<T> descriptor) {
        if (descriptor == null) return;
        var regObj = RegHelper.registerBlockWithItem(path(name(descriptor.nameTemplate())), () -> createBlock(descriptor));
        blockMap().put(part, regObj);
    }

    protected void registerWithoutItem(BlockPart part, BlockRegDescriptor<T> descriptor) {
        if (descriptor == null) return;
        var regObj = RegHelper.registerBlock(path(name(descriptor.nameTemplate())), () -> createBlock(descriptor));
        blockMap().put(part, regObj);
    }

    public Optional<RegSupplier<Block>> getBlock(BlockPart part) {
        return blockMap().containsKey(part) ? Optional.of(blockMap().get(part)) : Optional.empty();
    }

    public boolean hasParts(BlockPart... parts) {
        return Arrays.stream(parts).allMatch(blockPart -> blockMap().containsKey(blockPart));
    }

    public abstract EnumMap<BlockPart, RegSupplier<Block>> blockMap();
}
