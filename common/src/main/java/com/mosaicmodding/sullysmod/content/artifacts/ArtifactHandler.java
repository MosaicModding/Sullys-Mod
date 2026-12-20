package com.mosaicmodding.sullysmod.content.artifacts;

import com.mosaicmodding.sullysmod.core.SMConstants;
import com.mosaicmodding.sullysmod.registry.SMArtifacts;
import com.mosaicmodding.sullysmod.registry.datapack.SMTags;
import net.mehvahdjukaar.moonlight.api.client.PostShadersHelper;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;

public class ArtifactHandler {

    public static class Client {

        private static final PostShadersHelper.Group ARTIFACT_SHADER_GROUP = new PostShadersHelper.Group(path("artifact_shaders"), 0);

        public static void addArtifactDescription(ItemStack itemStack, Item.TooltipContext tooltipContext, TooltipFlag tooltipFlag, List<Component> components) {
            if (itemStack.is(SMTags.Items.ARTIFACTS)) {
                String descriptionKey = Util.makeDescriptionId("artifact", BuiltInRegistries.ITEM.getKey(itemStack.getItem())) + ".desc";
                if (I18n.exists(descriptionKey)) {
                    components.add(Component.translatable(descriptionKey).withStyle(SMConstants.Text.ARTIFACT_DESC_STYLE));
                }
            }
        }

        public static void handleStoneMaskShader(Minecraft mc) {
            if (mc.level == null) return;
            Player player = mc.player;
            if (player == null) return;

            ResourceLocation newShader = null;

            if (!player.isSpectator() && mc.options.getCameraType().isFirstPerson()) {
                if (player.getItemBySlot(EquipmentSlot.HEAD).is(SMArtifacts.STONE_MASK)) {
                    newShader = path("shaders/post/gray.json");
                }
            }

            PostShadersHelper.toggleEffect(newShader, ARTIFACT_SHADER_GROUP);
        }

    }
}
