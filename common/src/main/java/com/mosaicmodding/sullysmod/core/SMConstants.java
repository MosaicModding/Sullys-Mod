package com.mosaicmodding.sullysmod.core;

import com.mosaicmodding.sullysmod.SullysMod;
import dev.uraneptus.chromatica.ChromaticaCore;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.alchemy.Potion;

import java.util.HashMap;
import java.util.Map;

public class SMConstants {

    public static class Textures {

    }

    public static class Text {
        public static HashMap<String, String> TRANSLATABLES = new HashMap<>();
        public static Map<RegSupplier<Potion>, String> POTION_TRANSLATIONS = new HashMap<>();

        public static final Component MOD_TAB = createTranslatable("itemGroup.sullysmod.sullysmod_tab", "Sully's Mod");
        public static final Component ARTIFACTS_TAB = createTranslatable("itemGroup.sullysmod.artifact_tab", "Ancient Artifacts");

        private static final Style POLISHING_STYLE = Style.EMPTY.withColor(TextColor.fromRgb(8355711)).withItalic(true);
        public static final Style ARTIFACT_DESC_STYLE = Style.EMPTY.withColor(TextColor.fromRgb(13290210)).withItalic(true);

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
}
