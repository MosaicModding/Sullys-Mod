package com.mosaicmodding.sullysmod.content.artifacts;

import com.mosaicmodding.sullysmod.core.SMConstants;
import com.mosaicmodding.sullysmod.registry.SMArtifacts;
import com.mosaicmodding.sullysmod.registry.datapack.SMTags;
import net.minecraft.Util;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class ArtifactHandler {

    public static void addArtifactDescription(ItemStack itemStack, Item.TooltipContext tooltipContext, TooltipFlag tooltipFlag, List<Component> components) {
        if (itemStack.is(SMTags.Items.ARTIFACTS)) {
            String descriptionKey = Util.makeDescriptionId("artifact", BuiltInRegistries.ITEM.getKey(itemStack.getItem())) + ".desc";
            if (I18n.exists(descriptionKey)) {
                components.add(Component.translatable(descriptionKey).withStyle(SMConstants.Text.ARTIFACT_DESC_STYLE));
            }

            if (!itemStack.has(DataComponents.ATTRIBUTE_MODIFIERS)) return;

            if (!itemStack.is(SMArtifacts.BROKEN_BOTTLE.get()) && !itemStack.is(SMArtifacts.PRIMITIVE_KNIFE.get())) {
            }
        }
    }

    
}
