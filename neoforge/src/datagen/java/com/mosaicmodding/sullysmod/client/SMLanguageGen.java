package com.mosaicmodding.sullysmod.client;

import com.mosaicmodding.sullysmod.SullysMod;
import com.mosaicmodding.sullysmod.core.SMUtils;
import com.mosaicmodding.sullysmod.core.config.SMClientConfig;
import com.mosaicmodding.sullysmod.core.config.SMCommonConfig;
import com.mosaicmodding.sullysmod.core.constants.SMTextDefinitions;
import dev.uraneptus.chromatica_language.provider.ChromaticaDefaultLangProvider;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SolidBucketItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;

import java.util.Map;

public class SMLanguageGen extends ChromaticaDefaultLangProvider {

    public SMLanguageGen(PackOutput output) {
        super(output, SullysMod.ID);
    }

    @Override
    protected void addTranslations() {
        var modItems = SMUtils.getAllModItems();
        SMUtils.takeAll(modItems, i -> i.get() instanceof BlockItem blockItem && !(blockItem instanceof SolidBucketItem || blockItem instanceof ItemNameBlockItem));
        forItems(modItems);

        var modBlocks = SMUtils.getAllModBlocks();
        SMUtils.takeAll(modBlocks, i -> i.get() instanceof WallSignBlock);
        SMUtils.takeAll(modBlocks, i -> i.get() instanceof WallHangingSignBlock);
        forBlocks(modBlocks, this::modifyBlockNames);

        forEntities(SMUtils.getAllModEntityTypes());
        forMobEffects(SMUtils.getAllModMobEffects()); //TODO custom names for effects

        forStringMap(SMCommonConfig.HOLDER.getMissingTranslations());
        forStringMap(SMClientConfig.HOLDER.getMissingTranslations());
        if (!SMTextDefinitions.TRANSLATABLES.isEmpty()) {
            forStringMap(SMTextDefinitions.TRANSLATABLES);
        }

        if (!SMTextDefinitions.POTION_TRANSLATIONS.isEmpty()) {
            SMTextDefinitions.POTION_TRANSLATIONS.forEach(this::addPotionsForEffect);
        }


        //todo make this more convenient. probably through tessera
        add("subtitles.entity.bouldering_zombie.ambient", "Bouldering Zombie groans");
        add("subtitles.entity.bouldering_zombie.hurt", "Bouldering Zombie hurts");
        add("subtitles.entity.bouldering_zombie.death", "Bouldering Zombie dies");
    }

    protected void forStringMap(Map<String, String> map) {
        map.forEach(this::add);
    }

    private String modifyBlockNames(String name) {
        if ((!name.endsWith("_bricks"))) {
            if (name.contains("bricks")) {
                name = name.replaceFirst("bricks", "brick");
            }
        }
        if (name.endsWith("_carved")) {
            name = "carved_" + name.replaceFirst("_carved", "");
        }
        if (name.contains("_planks_")) {
            name = name.replace("_planks", "");
        }

        return name;
    }

    protected void addPotionsForEffect(RegSupplier<Potion> potionEffect, String name) {
        add(PotionContents.createItemStack(Items.POTION, potionEffect), "Potion of " + toTitleCase(name));
        add(PotionContents.createItemStack(Items.SPLASH_POTION, potionEffect), "Splash Potion of " + toTitleCase(name));
        add(PotionContents.createItemStack(Items.LINGERING_POTION, potionEffect), "Lingering Potion of " + toTitleCase(name));
        add(PotionContents.createItemStack(Items.TIPPED_ARROW, potionEffect), "Arrow of " + toTitleCase(name));
    }

    /* todo nah
    protected <I extends SoundEvent> void forSounds(List<Supplier<I>> soundSupplier) {
        soundSupplier.forEach(s -> {
            var modId = s.get().getLocation().getNamespace();
            var soundPath = s.get().getLocation().getPath();
            String nbtLocation = correctSoundName(soundPath).replaceAll("_", " ");
            nbtLocation = nbtLocation.substring(0, 1).toUpperCase() + nbtLocation.substring(1);
            add(modId + ".subtitle." + soundPath, nbtLocation);
        });
    }

    public String correctSoundName(String nbtLocation) {
        if ((nbtLocation.endsWith("_step"))) {
            return "footsteps";
        }
        if ((nbtLocation.endsWith("_place"))) {
            return "block_placed";
        }
        if ((nbtLocation.endsWith("_break"))) {
            return "block_broken";
        }
        if ((nbtLocation.endsWith("_hit"))) {
            return "block_breaking";
        }
        return nbtLocation;
    }

     */

}
