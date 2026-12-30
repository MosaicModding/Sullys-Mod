package com.mosaicmodding.sullysmod.client;

import com.mosaicmodding.sullysmod.SullysMod;
import com.mosaicmodding.sullysmod.core.SMUtils;
import com.mosaicmodding.sullysmod.registry.SMArtifacts;
import com.mosaicmodding.sullysmod.registry.SMItems;
import dev.uraneptus.chromatica_model_smithing.provider.item.ChromaticaItemModelSystem;
import dev.uraneptus.chromatica_model_smithing.smith.ChromaticaItemModelSmithTypes;
import dev.uraneptus.chromatica_model_smithing.smith.itemmodel.data.ChromaticaItemModelSystemData;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class SMItemModelGen extends ChromaticaItemModelSystem {

    public SMItemModelGen(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, SullysMod.ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        var data = new ChromaticaItemModelSystemData(this, SMUtils.getAllModItems());

        ChromaticaItemModelSmithTypes.SPAWN_EGG_ITEM.act(data, SMItems.BOULDERING_ZOMBIE_SPAWN_EGG.get());
        ChromaticaItemModelSmithTypes.SPAWN_EGG_ITEM.act(data, SMItems.MAULED_SPAWN_EGG.get());

        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMItems.MOLTEN_AMBER_BUCKET.get());

        setTexturePath("lanternfish");
        ChromaticaItemModelSmithTypes.SPAWN_EGG_ITEM.act(data, SMItems.LANTERNFISH_SPAWN_EGG.get());
        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMItems.LANTERNFISH_BUCKET.get());
        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMItems.LANTERNFISH.get());
        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMItems.COOKED_LANTERNFISH.get());

        setTexturePath("piranha");
        ChromaticaItemModelSmithTypes.SPAWN_EGG_ITEM.act(data, SMItems.PIRANHA_SPAWN_EGG.get());
        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMItems.PIRANHA_BUCKET.get());
        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMItems.PIRANHA.get());
        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMItems.COOKED_PIRANHA.get());
        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMItems.PIRANHA_TOOTH.get());
        ChromaticaItemModelSmithTypes.HANDHELD_ITEM.act(data, SMItems.THROWING_KNIFE.get());

        setTexturePath("gourds");
        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMItems.MINIMU_SLICE.get());
        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMItems.GIGANTO_SLICE.get());
        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMItems.MINIMU_SEEDS.get());
        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMItems.GIGANTO_SEEDS.get());
        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMItems.GOURD_STEW.get());

        setTexturePath("bug_meat");
        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMItems.BUG_MEAT.get());
        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMItems.COOKED_BUG_MEAT.get());

        setTexturePath("artifacts");
        SMArtifacts.MOD_ARTIFACTS.forEach(i -> {
            if (i.is(SMArtifacts.BROKEN_BOTTLE.get())) {
                brokenBottle(data);
            } else {
                ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, i.get());
            }
        });
        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMArtifacts.FIXABLE_CUP.getRight().get());
        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMArtifacts.FIXABLE_VASE.getRight().get());
        ChromaticaItemModelSmithTypes.GENERATED_ITEM.act(data, SMArtifacts.FIXABLE_BOWL.getRight().get());

        setTexturePath("petrified");//TODO the auto item gen in the block model should automatically use this path
    }

    public void brokenBottle(ChromaticaItemModelSystemData data) {
        var smith = ChromaticaItemModelSmithTypes.HANDHELD_ITEM.modifyResult(result -> result.builder().transforms()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(180, -90, 0).translation(0, 4, 0.5F).scale(0.85F, 0.85F, 0.85F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND).rotation(-180, 90, 0).translation(0, 4, 0.5F).scale(0.85F, 0.85F, 0.85F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(180, -90, 0).translation(1.13F, 3.2F, 1.13F).scale(0.68F, 0.68F, 0.68F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND).rotation(-180, 90, 0).translation(1.13F, 3.2F, 1.13F).scale(0.68F, 0.68F, 0.68F).end()
                .end());
        smith.act(data, SMArtifacts.BROKEN_BOTTLE.get());
    }
}
