package com.mosaicmodding.sullysmod.content.gourd;

import com.mosaicmodding.sullysmod.registry.SMMobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class GourdStewItem extends Item {
    private static final float AMPLIFIED_CHANCE = 0.1F;

    public GourdStewItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entityLiving) {
        if (!level.isClientSide()) {
            var effect = entityLiving.getRandom().nextBoolean()
                    ? SMMobEffects.MINIMU_EFFECT
                    : SMMobEffects.GIGANTO_EFFECT;
            int amplifier = entityLiving.getRandom().nextFloat() < AMPLIFIED_CHANCE ? 1 : 0;
            entityLiving.addEffect(new MobEffectInstance(effect, 3600, amplifier, false, false, false));
        }

        return super.finishUsingItem(stack, level, entityLiving);
    }
}
