package com.mosaicmodding.sullysmod.registry.registry_set.system;

import com.mosaicmodding.sullysmod.registry.registry_set.context.RegContext;
import dev.uraneptus.chromatica.ChromaticaBlockItemTagBundle;
import dev.uraneptus.chromatica.ChromaticaBlockProperties;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.moonlight.api.platform.TabAdderHelper;
import net.minecraft.world.level.block.Block;

import java.util.function.Function;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;

public abstract class AbstractBlockRegSet<T extends RegContext> {
    public final String id;
    public final String feature;
    public T regContext;

    public AbstractBlockRegSet(String id, String feature, T regContext) {
        this.id = id;
        this.feature = feature;
        this.regContext = regContext;
    }

    public String name(String name) {
        return name(name, "%s");
    }

    public String name(String name, String regex) {
        return name.replace(regex, id);
    }

    public ChromaticaBlockItemTagBundle createTag(String tag) {
        return new ChromaticaBlockItemTagBundle(path(id + "_" + tag));
    }

    protected RegSupplier<Block> registerWithItem(BlockRegDescriptor<T> descriptor) {
        return RegHelper.registerBlockWithItem(path(name(descriptor.nameTemplate())), () -> createBlock(descriptor));
    }

    protected RegSupplier<Block> registerWithoutItem(BlockRegDescriptor<T> descriptor) {
        return RegHelper.registerBlock(path(name(descriptor.nameTemplate())), () -> createBlock(descriptor));
    }

    protected Block createBlock(BlockRegDescriptor<T> descriptor) {
        Function<ChromaticaBlockProperties, Block> factory = descriptor.modifiedFactory() == null
                ? descriptor.defaultFactory().apply(regContext)
                : descriptor.modifiedFactory().get();
        return factory.apply(descriptor.properties().get());
    }

    public abstract void addToTab(TabAdderHelper helper);
}
