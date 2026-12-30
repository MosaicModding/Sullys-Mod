package com.mosaicmodding.sullysmod.content.piranha;

import com.mosaicmodding.sullysmod.registry.SMDamageTypes;
import com.mosaicmodding.sullysmod.registry.SMItems;
import com.mosaicmodding.sullysmod.registry.entity.SMEntityTypes;
import com.mosaicmodding.sullysmod.registry.sound.SMSoundEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

public class ThrownThrowingKnifeEntity extends AbstractArrow {

    public ThrownThrowingKnifeEntity(EntityType<? extends ThrownThrowingKnifeEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    /*
    public ThrownThrowingKnife(PlayMessages.SpawnEntity spawnEntity, Level level) {
        this(SMEntityTypes.THROWN_THROWING_KNIFE.get(), level);
    }

     */

    public ThrownThrowingKnifeEntity(double pX, double pY, double pZ, Level level, ItemStack pickupItemStack) {
        super(SMEntityTypes.THROWN_THROWING_KNIFE.get(), pX, pY, pZ, level, pickupItemStack, null);
    }

    public ThrownThrowingKnifeEntity(LivingEntity owner, Level level, ItemStack pickupItemStack) {
        super(SMEntityTypes.THROWN_THROWING_KNIFE.get(), owner, level, pickupItemStack, null);
        if (owner instanceof Player) {
            this.pickup = AbstractArrow.Pickup.ALLOWED;
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(SMItems.THROWING_KNIFE.get());
    }

    public boolean isInGround() {
        return this.inGround;
    }

    @Override
    protected void onHitEntity(EntityHitResult pResult) {
        Entity entity = pResult.getEntity();
        float f = 2.0F;

        if (!entity.onGround() && !entity.isSwimming()) { //todo isSwimming might not what we want
            f += 4.0F;
        }


        Entity owner = this.getOwner();
        var damagesource = this.damageSources().source(SMDamageTypes.THROWING_KNIFE, this, owner == null ? this : owner);
        if (entity.hurt(damagesource, f)) {
            if (entity.getType() == EntityType.ENDERMAN) {
                return;
            }

            if (this.level() instanceof ServerLevel serverLevel) {
                EnchantmentHelper.doPostAttackEffectsWithItemSource(serverLevel, entity, damagesource, this.getWeaponItem());
            }

            if (entity instanceof LivingEntity livingEntity) {
                this.doPostHurtEffects(livingEntity);
            }

            this.discard();
        } else {
            this.setDeltaMovement(this.getDeltaMovement().scale(-0.1D));
            this.setYRot(this.getYRot() + 180.0F);
            this.yRotO += 180.0F;
            if (!this.level().isClientSide && this.getDeltaMovement().lengthSqr() < 1.0E-7D) {
                if (this.pickup == AbstractArrow.Pickup.ALLOWED) {
                    this.spawnAtLocation(this.getPickupItem(), 0.1F);
                }

                this.discard();
            }
        }
        this.playSound(SMSoundEvents.THROWING_KNIFE_HIT.get(), 1.0F, 1.0F);
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SMSoundEvents.THROWING_KNIFE_HIT_GROUND.get();
    }


    @Override
    protected float getWaterInertia() {
        return 0.7F;
    }

    @Override
    public boolean shouldRender(double pX, double pY, double pZ) {
        return true;
    }
}
