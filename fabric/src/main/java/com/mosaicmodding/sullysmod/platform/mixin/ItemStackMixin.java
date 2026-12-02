package com.mosaicmodding.sullysmod.platform.mixin;

import com.mosaicmodding.sullysmod.registry.datapack.SMTags;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public class ItemStackMixin {

    //This needs to be a fabric mixin, cuz in neo the addAttributeTooltips method isn't used anymore
    @Inject(method = "addAttributeTooltips(Ljava/util/function/Consumer;Lnet/minecraft/world/entity/player/Player;)V",
            at = @At("HEAD"),
            cancellable = true)
    public void removeAttributeTooltip(Consumer<Component> tooltipAdder, Player player, CallbackInfo ci) {
        ItemStack stack = (ItemStack) ((Object) (this));
        if (stack.is(SMTags.Items.HIDE_ATTRIBUTE_TOOLTIP)) {
            ci.cancel();
        }
    }
}
