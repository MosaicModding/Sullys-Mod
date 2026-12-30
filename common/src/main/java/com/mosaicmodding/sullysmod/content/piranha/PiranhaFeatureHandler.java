package com.mosaicmodding.sullysmod.content.piranha;

import com.mosaicmodding.sullysmod.core.constants.SMTextDefinitions;
import com.mosaicmodding.sullysmod.registry.SMItems;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class PiranhaFeatureHandler {

    public static class Client {

        public static void addArtifactDescription(ItemStack itemStack, List<Component> components) {
            if (!itemStack.is(SMItems.THROWING_KNIFE.get())) return;
            components.add(CommonComponents.EMPTY);
            components.add(SMTextDefinitions.WHEN_THROWN_TOOLTIP);
            components.add(SMTextDefinitions.THROWING_KNIFE_DAMAGE);
            components.add(SMTextDefinitions.THROWING_KNIFE_AIR_DAMAGE);
        }
    }
}
