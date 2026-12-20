package com.mosaicmodding.sullysmod.content.artifacts;

import com.mosaicmodding.sullysmod.registry.properties.SMItemProperties;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class LostRecipeBookItem extends Item {

    public LostRecipeBookItem() {
        super(SMItemProperties.ARTIFACT());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        if (!(level instanceof ServerLevel serverLevel)) return super.use(level, player, usedHand);
        var serverPlayer = (ServerPlayer) player;

        List<RecipeHolder<?>> unknownRecipes = new ArrayList<>();

        for (RecipeHolder<?> recipe : serverLevel.getRecipeManager().getRecipes()) {
            if (!serverPlayer.getRecipeBook().contains(recipe)) {
                unknownRecipes.add(recipe);
            }
        }

        ItemStack itemInHand = player.getItemInHand(usedHand);

        RecipeHolder<?> recipe = unknownRecipes.get(player.getRandom().nextInt(unknownRecipes.size()));
        serverPlayer.awardRecipes(List.of(recipe));
        serverLevel.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS);
        if (!player.getAbilities().instabuild) {
            player.setItemInHand(usedHand, ItemStack.EMPTY);
        }

        return InteractionResultHolder.sidedSuccess(itemInHand, level.isClientSide());
    }
}
