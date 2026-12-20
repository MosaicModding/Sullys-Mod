package com.mosaicmodding.sullysmod.client.rendering.item_extensions;

import com.mosaicmodding.sullysmod.client.model.MinersHelmetModel;
import net.mehvahdjukaar.moonlight.api.client.ItemRenderExtension;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class MinersHelmetExtension implements ItemRenderExtension {

    HumanoidModel<?> model;

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
        if (slot == EquipmentSlot.HEAD) {
            model = MinersHelmetModel.INSTANCE;
            model.head.copyFrom(original.head);
            return model;
        }
        return original;
    }
}
