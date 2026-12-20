package com.mosaicmodding.sullysmod.content.gourd;

import com.mosaicmodding.sullysmod.registry.SMMobEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class SizeChangeEffect extends MobEffect {

    public SizeChangeEffect(int color) {
        super(MobEffectCategory.NEUTRAL, color);
    }

    @Override
    public void onEffectAdded(LivingEntity livingEntity, int amplifier) {
        super.onEffectAdded(livingEntity, amplifier);

        if (hasOpposite(livingEntity)) {
            livingEntity.removeEffect(SMMobEffects.GIGANTO_EFFECT);
            livingEntity.removeEffect(SMMobEffects.MINIMU_EFFECT);
        }
    }

    private boolean hasOpposite(LivingEntity entity) {
        if (this == SMMobEffects.GIGANTO_EFFECT.get()) {
            return entity.hasEffect(SMMobEffects.MINIMU_EFFECT);
        }
        if (this == SMMobEffects.MINIMU_EFFECT.get()) {
            return entity.hasEffect(SMMobEffects.GIGANTO_EFFECT);
        }
        return false;
    }
}
