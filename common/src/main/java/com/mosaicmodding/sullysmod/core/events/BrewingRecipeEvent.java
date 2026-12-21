package com.mosaicmodding.sullysmod.core.events;

import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;

public interface BrewingRecipeEvent {
    void register(Holder<Potion> base, Item input, Holder<Potion> result, String feature);
}
