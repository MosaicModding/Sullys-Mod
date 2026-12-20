package com.mosaicmodding.sullysmod.registry.registry_sets;

import dev.uraneptus.chromatica.ChromaticaBlockItemTagBundle;
import net.mehvahdjukaar.moonlight.api.platform.TabAdderHelper;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;

public abstract class AbstractBlockRegistrySet {
    public final String id;
    public final String feature;

    public AbstractBlockRegistrySet(String id, String feature) {
        this.id = id;
        this.feature = feature;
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

    public abstract void addToTab(TabAdderHelper helper);
}
