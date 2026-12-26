package com.mosaicmodding.sullysmod.registry.registry_set.context;

import net.minecraft.world.level.block.state.properties.WoodType;

public record WoodSetContext(WoodType woodType, int buttonTicksPressed) implements RegContext {}
