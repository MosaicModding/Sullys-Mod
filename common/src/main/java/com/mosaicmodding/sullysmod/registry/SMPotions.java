package com.mosaicmodding.sullysmod.registry;

import com.mosaicmodding.sullysmod.core.config.SMCommonConfig;
import com.mosaicmodding.sullysmod.core.constants.SMTextDefinitions;
import com.mosaicmodding.sullysmod.core.events.BrewingRecipeEvent;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;

import java.util.function.Supplier;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;

public class SMPotions {

    public static final RegSupplier<Potion> MINIMU_POTION = register("minimu", () -> new Potion(new MobEffectInstance(SMMobEffects.MINIMU_EFFECT, 3600)));
    public static final RegSupplier<Potion> MINIMU_POTION_LONG = register("minimu", "long", () -> new Potion(new MobEffectInstance(SMMobEffects.MINIMU_EFFECT, 18000)));

    public static final RegSupplier<Potion> GIGANTO_POTION = register("giganto", () -> new Potion(new MobEffectInstance(SMMobEffects.GIGANTO_EFFECT, 3600)));
    public static final RegSupplier<Potion> GIGANTO_POTION_LONG = register("giganto", "long", () -> new Potion(new MobEffectInstance(SMMobEffects.GIGANTO_EFFECT, 18000)));

    public static final RegSupplier<Potion> UNLUCK = register("unluck", "", "Bad Luck", () -> new Potion(new MobEffectInstance(MobEffects.UNLUCK, 6000)));

    public static final RegSupplier<Potion> RESISTANCE = register("resistance", () -> new Potion(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1800)));
    public static final RegSupplier<Potion> LONG_RESISTANCE = register("resistance", "long", () -> new Potion(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 3600)));
    public static final RegSupplier<Potion> STRONG_RESISTANCE = register("resistance", "strong", () -> new Potion(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1000, 1)));

    public static void addBrewingRecipes(BrewingRecipeEvent event) {
        event.register(Potions.AWKWARD, SMItems.MINIMU_SLICE.get(), MINIMU_POTION, SMCommonConfig.GOURDS.getSecond());
        event.register(MINIMU_POTION, Items.REDSTONE, MINIMU_POTION_LONG, SMCommonConfig.GOURDS.getSecond());

        event.register(Potions.AWKWARD, SMItems.GIGANTO_SLICE.get(), GIGANTO_POTION, SMCommonConfig.GOURDS.getSecond());
        event.register(GIGANTO_POTION, Items.REDSTONE, GIGANTO_POTION_LONG, SMCommonConfig.GOURDS.getSecond());

        /* todo
        event.register(Potions.AWKWARD, SMItems.JADE.get(), Potions.LUCK, SMFeatures.JADE);
         */
        event.register(Potions.LUCK, Items.FERMENTED_SPIDER_EYE, SMPotions.UNLUCK, SMCommonConfig.ENABLE_UNLUCK_POTION.getSecond());
        /* todo
        event.register(Potions.AWKWARD, SMItems.TORTOISE_SCUTE.get(), SMPotions.RESISTANCE.get(), SMFeatures.RESISTANCE_POTION);
         */
        event.register(SMPotions.RESISTANCE, Items.REDSTONE, SMPotions.LONG_RESISTANCE, SMCommonConfig.ENABLE_RESISTANCE_POTION.getSecond());
        event.register(SMPotions.RESISTANCE, Items.GLOWSTONE_DUST, SMPotions.STRONG_RESISTANCE, SMCommonConfig.ENABLE_RESISTANCE_POTION.getSecond());


    }

    static RegSupplier<Potion> register(String name, Supplier<Potion> potion) {
        return register(name, "", "", potion);
    }

    static RegSupplier<Potion> register(String name, String prefix, Supplier<Potion> potion) {
        return register(name, prefix, "", potion);
    }

    static RegSupplier<Potion> register(String name, String prefix, String customName, Supplier<Potion> potion) {
        var regName = prefix.isEmpty() ? name : prefix + "_" + name;
        var obj = RegHelper.register(path(regName), potion, Registries.POTION);

        if (customName.isEmpty()) {
            customName = name;
        }

        SMTextDefinitions.addPotionTranslation(obj, customName);
        return obj;
    }

    public static void init() {}
}
