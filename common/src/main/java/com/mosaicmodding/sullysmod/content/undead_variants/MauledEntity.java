package com.mosaicmodding.sullysmod.content.undead_variants;

import com.mosaicmodding.sullysmod.registry.sound.SMSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;

public class MauledEntity extends AbstractSkeleton {

    private static final ResourceLocation SKINLESS_SPEED_MODIFIER = path("skinless_speed_modifier");
    private static final EntityDataAccessor<Boolean> SKINLESS = SynchedEntityData.defineId(MauledEntity.class, EntityDataSerializers.BOOLEAN);

    public MauledEntity(EntityType<? extends MauledEntity> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractSkeleton.createAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.15)
                .add(Attributes.MAX_HEALTH, 26);
    }

    @Override
    public void tick() {
        super.tick();

        LivingEntity target = this.getTarget();
        if (target == null) return;
        var distanceToTarget = this.distanceToSqr(target);
        ItemStack itemstack = this.getItemInHand(InteractionHand.MAIN_HAND);
        double requiredDistance = this.isSkinless() ? 50 : 20;
        if (distanceToTarget < requiredDistance) {
            if (itemstack.is(Items.IRON_SWORD)) return;
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        } else {
            if (itemstack.is(Items.BOW)) return;
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        }
    }

    private void removeSkinlessSpeedBoost() {
        AttributeInstance attributeinstance = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attributeinstance != null) {
            if (attributeinstance.getModifier(SKINLESS_SPEED_MODIFIER) != null) {
                attributeinstance.removeModifier(SKINLESS_SPEED_MODIFIER);
            }
        }
    }

    protected void addSkinlessSpeedBoost() {
        AttributeInstance attributeinstance = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attributeinstance == null || attributeinstance.getModifier(SKINLESS_SPEED_MODIFIER) != null) {
            return;
        }
        attributeinstance.addTransientModifier(new AttributeModifier(SKINLESS_SPEED_MODIFIER, 0.1D, AttributeModifier.Operation.ADD_VALUE));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SKINLESS, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putBoolean("isSkinless", this.isSkinless());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        this.setSkinless(pCompound.getBoolean("isSkinless"));
    }

    @Override
    public boolean hurt(DamageSource pSource, float pAmount) {
        boolean isHurt = super.hurt(pSource, pAmount);
        if (!this.isSkinless() && isHurt && (this.isDeadOrDying() || this.getHealth() <= this.getMaxHealth() / 2)) {
            turnSkinless();
            return true;
        }
        return isHurt;
    }

    public void turnSkinless() {
        if (!(this.level() instanceof ServerLevel level)) return;

        RandomSource random = level.getRandom();
        if (random.nextFloat() < 0.5F) {
            this.spawnAtLocation(Items.ROTTEN_FLESH);
        }
        level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.ROTTEN_FLESH)), this.getX(), this.getY(), this.getZ(), 8, 0, 0.8, 0 , 0.1D);
        this.playSound(SMSoundEvents.MAULED_SHED.get(), 1.7F, 1.0F);
        this.setSkinless(true);
        addSkinlessSpeedBoost();
    }

    public static boolean checkMauledSpawnRules(EntityType<? extends MauledEntity> entityType, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return pos.getY() < 0 && Monster.checkMonsterSpawnRules(entityType, level, spawnType, pos, random);
    }

    public boolean isSkinless() {
        return this.entityData.get(SKINLESS);
    }

    public void setSkinless(boolean skinless) {
        this.entityData.set(SKINLESS, skinless);
    }

    protected SoundEvent getAmbientSound() {
        return SMSoundEvents.MAULED_AMBIENT.get();
    }

    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return SMSoundEvents.MAULED_HURT.get();
    }

    protected SoundEvent getDeathSound() {
        return SMSoundEvents.MAULED_DEATH.get();
    }

    @Override
    protected SoundEvent getStepSound() {
        return SMSoundEvents.MAULED_STEP.get();
    }
}
