package com.mosaicmodding.sullysmod.server;

import com.mosaicmodding.sullysmod.registry.SMDamageTypes;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.damagesource.DamageType;

public class SMDamageTypeGen {
    public static void add(BootstrapContext<DamageType> context) {
        SMDamageTypes.REGISTRIES.forEach(context::register);
    }
}
