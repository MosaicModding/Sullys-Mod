package com.mosaicmodding.sullysmod.registry.block;

import com.mosaicmodding.sullysmod.mixin.accessors.WoodTypeAccessor;
import com.mosaicmodding.sullysmod.registry.sound.SMBlockSoundEvents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.properties.WoodType;

public class SMWoodTypes {
    public static final WoodType PETRIFIED = WoodTypeAccessor.register(new WoodType("sullysmod:petrified", SMBlockSetTypes.PETRIFIED,
            SMBlockSetTypes.PETRIFIED.soundType(), SMBlockSoundEvents.PETRIFIED_WOOD, SoundEvents.FENCE_GATE_CLOSE, SoundEvents.FENCE_GATE_OPEN)); //TODO add our own sound types & sound events
}
