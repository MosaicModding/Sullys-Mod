package com.mosaicmodding.sullysmod.content.piranha;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mosaicmodding.sullysmod.registry.sound.SMSoundEvents;
import net.mehvahdjukaar.moonlight.api.item.IFirstPersonAnimationProvider;
import net.mehvahdjukaar.moonlight.api.item.IThirdPersonAnimationProvider;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

//TODO add tooltip
public class ThrowingKnifeItem extends Item implements IFirstPersonAnimationProvider, IThirdPersonAnimationProvider {

    public ThrowingKnifeItem(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack pStack) {
        return UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entityLiving, int timeLeft) {
        if (entityLiving instanceof Player player) {
            int i = this.getUseDuration(stack, entityLiving) - timeLeft;
            if (i >= 7) {
                if (!level.isClientSide) {

                    ThrownThrowingKnifeEntity thrownThrowingKnife = new ThrownThrowingKnifeEntity(player, level, stack);
                    thrownThrowingKnife.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.5F, 0.0F);
                    if (player.getAbilities().instabuild) {
                        thrownThrowingKnife.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                    }
                    level.addFreshEntity(thrownThrowingKnife);
                    level.playSound(null, thrownThrowingKnife, SMSoundEvents.THROWING_KNIFE_THROW.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
                    stack.consume(1, player);
                }

                player.awardStat(Stats.ITEM_USED.get(this));
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pHand) {
        pPlayer.startUsingItem(pHand);
        return InteractionResultHolder.consume(pPlayer.getItemInHand(pHand));
    }

    @Override
    public void animateItemFirstPerson(Player entity, ItemStack stack, InteractionHand hand, HumanoidArm arm, PoseStack poseStack, float partialTicks, float pitch, float attackAnim, float handHeight) {
        if (!entity.isUsingItem() || entity.getUseItemRemainingTicks() <= 0 || entity.getUsedItemHand() != hand) return;

        float i = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        //poseStack.translate(i * 0.56F, -0.52F + equipProcess * -0.6F, -0.72F);

        poseStack.translate(i * -0.33F, 0.55F, 0.07F);
        poseStack.mulPose(Axis.XP.rotationDegrees(23.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(i * 48.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(i * 13.0F));

        float drawDuration = (float)stack.getUseDuration(entity) - ((float)entity.getUseItemRemainingTicks() - partialTicks + 1.0F);
        float f11 = drawDuration / 10.0F;
        if (f11 > 1.0F) {
            f11 = 1.0F;
        }

        if (f11 > 0.1F) {
            float f14 = Mth.sin((drawDuration - 0.1F) * 1.3F);
            float f17 = f11 - 0.1F;
            float f19 = f14 * f17;
            poseStack.translate(f19 * 0.0F, f19 * 0.004F, f19 * 0.0F);
        }

        poseStack.translate(0.0F, 0.0F, f11 * 0.2F);
        poseStack.scale(1.0F, 1.0F, 1.0F + f11 * 0.2F);
        poseStack.mulPose(Axis.YN.rotationDegrees(i * 45.0F));


    }

    @Override
    public <T extends LivingEntity> boolean poseRightArm(ItemStack stack, HumanoidModel<T> model, T entity, HumanoidArm mainHand) {
        if (entity.getUseItemRemainingTicks() > 0 && entity.getUseItem().is(this)) {
            model.rightArm.xRot = (model.rightArm.xRot - 2.8F) + (model.head.xRot + 0.5F);
            model.rightArm.yRot = 0.0F + (model.head.yRot + 0.13F);
            return true;
        }
        return false;
    }

    @Override
    public <T extends LivingEntity> boolean poseLeftArm(ItemStack stack, HumanoidModel<T> model, T entity, HumanoidArm mainHand) {
        if (entity.getUseItemRemainingTicks() > 0 && entity.getUseItem().is(this)) {
            model.leftArm.xRot = (model.leftArm.xRot - 2.5F) + (model.head.xRot + 0.5F);
            model.leftArm.yRot = 0.0F + (model.head.yRot + 0.13F);
            return true;
        }
        return false;
    }
}
