package com.mosaicmodding.sullysmod.registry;

import com.mosaicmodding.sullysmod.core.SMConstants;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;

import java.util.function.Supplier;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;

//TODO add recipes, I'm to tired to do that now
public class SMPotions {

    public static final RegSupplier<Potion> MINIMU_POTION = register("minimu", () -> new Potion(new MobEffectInstance(SMMobEffects.MINIMU_EFFECT, 3600)));
    public static final RegSupplier<Potion> MINIMU_POTION_LONG = register("minimu", "long", () -> new Potion(new MobEffectInstance(SMMobEffects.MINIMU_EFFECT, 18000)));

    public static final RegSupplier<Potion> GIGANTO_POTION = register("giganto", () -> new Potion(new MobEffectInstance(SMMobEffects.GIGANTO_EFFECT, 3600)));
    public static final RegSupplier<Potion> GIGANTO_POTION_LONG = register("giganto", "long", () -> new Potion(new MobEffectInstance(SMMobEffects.GIGANTO_EFFECT, 18000)));

    public static RegSupplier<Potion> register(String name, Supplier<Potion> potion) {
        return register(name, "", "", potion);
    }

    public static RegSupplier<Potion> register(String name, String prefix, Supplier<Potion> potion) {
        return register(name, prefix, "", potion);
    }

    public static RegSupplier<Potion> register(String name, String prefix, String customName, Supplier<Potion> potion) {
        var regName = prefix.isEmpty() ? name : prefix + "_" + name;
        var obj = RegHelper.register(path(regName), potion, Registries.POTION);

        if (customName.isEmpty()) {
            customName = name;
        }

        SMConstants.Text.addPotionTranslation(obj, customName);
        return obj;
    }

    public static void init() {}
}
