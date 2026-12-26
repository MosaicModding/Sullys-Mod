package com.mosaicmodding.sullysmod.registry.registry_set.system;

import com.mosaicmodding.sullysmod.registry.registry_set.context.RegContext;
import dev.uraneptus.chromatica.ChromaticaBlockProperties;
import net.minecraft.world.level.block.Block;

import java.util.EnumMap;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

public interface RegistrySetBuilder<C extends RegContext, S extends AbstractBlockRegSet<C>, B extends RegistrySetBuilder<C, S, B>> {
    EnumMap<BlockPart, BlockRegDescriptor<C>> getRegDescriptors();
    S build();
    B self();

    default Function<C, Function<ChromaticaBlockProperties, Block>> fixed(Function<ChromaticaBlockProperties, Block> factory) {
        return context -> factory;
    }

    default void add(BlockPart part, String nameTemplate, Supplier<ChromaticaBlockProperties> properties, Function<C, Function<ChromaticaBlockProperties, Block>> defaultFactory) {
        getRegDescriptors().put(part, new BlockRegDescriptor<C>(nameTemplate, properties, defaultFactory, null));
    }

    default B modifyProperties(BlockPart part, Supplier<ChromaticaBlockProperties> properties) {
        var descriptor = getDescriptor(part);
        getRegDescriptors().put(part, descriptor.withProperties(Objects.requireNonNull(properties)));
        return self();
    }

    default B modifyFactory(BlockPart part, Supplier<Function<ChromaticaBlockProperties, Block>> factory) {
        var descriptor = getDescriptor(part);
        getRegDescriptors().put(part, descriptor.withModifiedFactory(Objects.requireNonNull(factory)));
        return self();
    }

    default B disable(BlockPart part) {
        getRegDescriptors().remove(part);
        return self();
    }

    default BlockRegDescriptor<C> getDescriptor(BlockPart part) {
        return Objects.requireNonNull(getRegDescriptors().get(Objects.requireNonNull(part)), "Unknown wood block part: " + part);
    }
}
