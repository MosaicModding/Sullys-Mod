package com.mosaicmodding.sullysmod.registry;

import com.mosaicmodding.sullysmod.core.SMConstants;
import com.mosaicmodding.sullysmod.core.config.SMCommonConfig;
import com.mosaicmodding.sullysmod.core.events.BrewingRecipeEvent;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;

import java.util.function.Supplier;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;

//TODO add recipes, I'm to tired to do that now
public class SMPotions {

    public static final RegSupplier<Potion> MINIMU_POTION = register("minimu", () -> new Potion(new MobEffectInstance(SMMobEffects.MINIMU_EFFECT, 3600)));
    public static final RegSupplier<Potion> MINIMU_POTION_LONG = register("minimu", "long", () -> new Potion(new MobEffectInstance(SMMobEffects.MINIMU_EFFECT, 18000)));

    public static final RegSupplier<Potion> GIGANTO_POTION = register("giganto", () -> new Potion(new MobEffectInstance(SMMobEffects.GIGANTO_EFFECT, 3600)));
    public static final RegSupplier<Potion> GIGANTO_POTION_LONG = register("giganto", "long", () -> new Potion(new MobEffectInstance(SMMobEffects.GIGANTO_EFFECT, 18000)));

    public static void addBrewingRecipes(BrewingRecipeEvent event) {
        event.register(Potions.AWKWARD, SMItems.MINIMU_SLICE.get(), MINIMU_POTION, SMCommonConfig.GOURDS.getSecond());
        event.register(MINIMU_POTION, Items.REDSTONE, MINIMU_POTION_LONG, SMCommonConfig.GOURDS.getSecond());

        event.register(Potions.AWKWARD, SMItems.GIGANTO_SLICE.get(), GIGANTO_POTION, SMCommonConfig.GOURDS.getSecond());
        event.register(GIGANTO_POTION, Items.REDSTONE, GIGANTO_POTION_LONG, SMCommonConfig.GOURDS.getSecond());

        /* todo
        event.register(Potions.AWKWARD, SMItems.JADE.get(), Potions.LUCK, SMFeatures.JADE);
        event.register(Potions.LUCK, Items.FERMENTED_SPIDER_EYE, SMPotions.UNLUCK.get(), SMFeatures.UNLUCK_POTION);
        event.register(Potions.AWKWARD, SMItems.TORTOISE_SCUTE.get(), SMPotions.RESISTANCE.get(), SMFeatures.RESISTANCE_POTION);
        event.register(SMPotions.RESISTANCE.get(), Items.REDSTONE, SMPotions.LONG_RESISTANCE.get(), SMFeatures.RESISTANCE_POTION);
        event.register(SMPotions.RESISTANCE.get(), Items.GLOWSTONE_DUST, SMPotions.STRONG_RESISTANCE.get(), SMFeatures.RESISTANCE_POTION);

         */
    }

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
