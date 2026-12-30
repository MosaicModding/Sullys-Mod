package com.mosaicmodding.sullysmod.core.constants;

import com.mosaicmodding.sullysmod.SullysMod;
import dev.uraneptus.chromatica.ChromaticaCore;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.alchemy.Potion;

import java.util.HashMap;
import java.util.Map;

public class SMTextDefinitions {
    public static HashMap<String, String> TRANSLATABLES = new HashMap<>();
    public static Map<RegSupplier<Potion>, String> POTION_TRANSLATIONS = new HashMap<>();

    private static final Style POLISHING_STYLE = Style.EMPTY.withColor(TextColor.fromRgb(8355711)).withItalic(true);
    public static final Style ARTIFACT_DESC_STYLE = Style.EMPTY.withColor(TextColor.fromRgb(13290210)).withItalic(true);

    public static final Component MOD_TAB = createTranslatable("itemGroup.sullysmod.sullysmod_tab", "Sully's Mod");
    public static final Component ARTIFACTS_TAB = createTranslatable("itemGroup.sullysmod.artifact_tab", "Ancient Artifacts");

    //TODO might be better to not define these damage values here
    public static final Component WHEN_THROWN_TOOLTIP = createModTranslatable("item.modifiers.thrown", "When Thrown:").withStyle(ChatFormatting.GRAY);
    public static final Component THROWING_KNIFE_DAMAGE = createModTranslatable("item.throwing_knife.damage", " 2 Attack Damage").withStyle(ChatFormatting.DARK_GREEN);
    public static final Component THROWING_KNIFE_AIR_DAMAGE = createModTranslatable("item.throwing_knife.damage.air", " 4 Airborne Bonus").withStyle(ChatFormatting.GOLD);



    public static MutableComponent createTranslatable(String translatable, String translation) {
        if (ChromaticaCore.PLAT_HELPER.isDuringDatagen()) {
            TRANSLATABLES.put(translatable, translation);
        }
        return Component.translatable(translatable);
    }

    public static MutableComponent createModTranslatable(String translatable, String translation) {
        return createTranslatable(SullysMod.ID + "." + translatable, translation);
    }

    public static void artifactDesc(String artifactName, String desc) {
        createTranslatable("artifact.sullysmod." + artifactName + ".desc", desc);
    }

    public static void addPotionTranslation(RegSupplier<Potion> potion, String translation) {
        if (ChromaticaCore.PLAT_HELPER.isDuringDatagen()) {
            POTION_TRANSLATIONS.put(potion, translation);
        }
    }

    public static void init() {}
}
