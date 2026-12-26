package com.mosaicmodding.sullysmod.registry.registry_set.system;

import com.mosaicmodding.sullysmod.registry.registry_set.context.RegContext;
import dev.uraneptus.chromatica.ChromaticaBlockProperties;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Supplier;

public record BlockRegDescriptor<T extends RegContext>(String nameTemplate,
                                                       Supplier<ChromaticaBlockProperties> properties,
                                                       Function<T, Function<ChromaticaBlockProperties, Block>> defaultFactory,
                                                       @Nullable Supplier<Function<ChromaticaBlockProperties, Block>> modifiedFactory) {

    public BlockRegDescriptor<T> withProperties(Supplier<ChromaticaBlockProperties> properties) {
        return new BlockRegDescriptor<>(nameTemplate, properties, defaultFactory, modifiedFactory);
    }

    public BlockRegDescriptor<T> withModifiedFactory(Supplier<Function<ChromaticaBlockProperties, Block>> factory) {
        return new BlockRegDescriptor<>(nameTemplate, properties, defaultFactory, factory);
    }
}
