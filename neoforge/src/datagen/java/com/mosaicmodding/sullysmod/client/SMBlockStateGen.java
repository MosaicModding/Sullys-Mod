package com.mosaicmodding.sullysmod.client;

import com.mosaicmodding.sullysmod.SullysMod;
import com.mosaicmodding.sullysmod.content.amber.AmberLayeredCauldronBlock;
import com.mosaicmodding.sullysmod.core.SMUtils;
import com.mosaicmodding.sullysmod.registry.SMArtifacts;
import com.mosaicmodding.sullysmod.registry.SMBlocks;
import com.mosaicmodding.sullysmod.registry.registry_set.SimpleBlockRegistrySet;
import com.mosaicmodding.sullysmod.registry.registry_set.WoodBlockRegistrySet;
import com.mosaicmodding.sullysmod.registry.registry_set.system.BlockPart;
import dev.uraneptus.chromatica_model_smithing.provider.block.ChromaticaBlockStateSystem;
import dev.uraneptus.chromatica_model_smithing.provider.item.ChromaticaItemModelSystem;
import dev.uraneptus.chromatica_model_smithing.smith.ChromaticaBlockStateSmithTypes;
import dev.uraneptus.chromatica_model_smithing.smith.ChromaticaItemModelSmithTypes;
import dev.uraneptus.chromatica_model_smithing.smith.blockstate.ChromaticaBlockStateSmith;
import dev.uraneptus.chromatica_model_smithing.smith.blockstate.ChromaticaBlockStateSystemData;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import javax.annotation.Nullable;
import java.util.Collection;

public class SMBlockStateGen extends ChromaticaBlockStateSystem {

    public SMBlockStateGen(PackOutput output, ExistingFileHelper exFileHelper, ChromaticaItemModelSystem itemModelProvider) {
        super(output, SullysMod.ID, exFileHelper, itemModelProvider);
    }

    @Override
    protected void registerStatesAndModels() {
        var data = new ChromaticaBlockStateSystemData<>(this, SMUtils.getAllModBlocks()::remove);

        setTexturePath("amber");
        ChromaticaBlockStateSmithTypes.FULL_BLOCK_NO_ITEM.act(data, SMBlocks.AMBER);
        ChromaticaBlockStateSmithTypes.FULL_BLOCK.act(data, SMBlocks.AMBER_SOLID);
        ChromaticaBlockStateSmithTypes.FULL_BLOCK.act(data, SMBlocks.ROUGH_AMBER);

        createForBlockSet(data, SMBlocks.AMBER_BLOCK_SET);
        AMBER_CAULDRON.act(data, SMBlocks.AMBER_CAULDRON);

        setTexturePath("petrified");
        createForWoodSet(data, SMBlocks.PETRIFIED_WOOD_BLOCK_SET);

        setTexturePath("gourds");
        ChromaticaBlockStateSmithTypes.BOTTOM_TOP_BLOCK.act(data, SMBlocks.GIGANTO_GOURD);
        ChromaticaBlockStateSmithTypes.BOTTOM_TOP_BLOCK.act(data, SMBlocks.MINIMU_GOURD);
        ChromaticaBlockStateSmithTypes.ORIENTABLE_WITH_BOTTOM_BLOCK.act(data, SMBlocks.CARVED_GIGANTO_GOURD);
        ChromaticaBlockStateSmithTypes.ORIENTABLE_WITH_BOTTOM_BLOCK.act(data, SMBlocks.CARVED_MINIMU_GOURD);
        ChromaticaBlockStateSmithTypes.ORIENTABLE_WITH_BOTTOM_BLOCK.act(data, SMBlocks.GIGANTO_GOURD_LANTERN);
        ChromaticaBlockStateSmithTypes.ORIENTABLE_WITH_BOTTOM_BLOCK.act(data, SMBlocks.MINIMU_GOURD_LANTERN);

        //todo requires a chromatica update
        //ChromaticaBlockStateSmithTypes.CROSS_CROP_MODEL_BLOCK.act(data, ChromaticaItemModelSmithTypes.NO_DATAGEN, SMBlocks.GIGANTO_GOURD_CROP);
        //ChromaticaBlockStateSmithTypes.CROSS_CROP_MODEL_BLOCK.act(data, ChromaticaItemModelSmithTypes.NO_DATAGEN, SMBlocks.MINIMU_GOURD_CROP);

        setTexturePath("artifacts");
        basedOnTemplate(data, SMArtifacts.FIXABLE_BOWL.getLeft(), "bowl", false, data.provider().getVanillaBlockTexture(Blocks.TERRACOTTA));
        basedOnTemplate(data, SMArtifacts.FIXABLE_BOWL.getRight(), "bowl", false, data.provider().getVanillaBlockTexture(Blocks.TERRACOTTA));
        basedOnTemplate(data, SMArtifacts.FIXABLE_VASE.getLeft(), "vase", false, data.provider().getVanillaBlockTexture(Blocks.TERRACOTTA));
        basedOnTemplate(data, SMArtifacts.FIXABLE_VASE.getRight(), "vase", false, data.provider().getVanillaBlockTexture(Blocks.TERRACOTTA));
        basedOnTemplate(data, SMArtifacts.FIXABLE_CUP.getLeft(), "cup", false, data.provider().getVanillaBlockTexture(Blocks.TERRACOTTA));
        basedOnTemplate(data, SMArtifacts.FIXABLE_CUP.getRight(), "cup", false, data.provider().getVanillaBlockTexture(Blocks.TERRACOTTA));
        basedOnTemplate(data, SMArtifacts.GOLDEN_IDOL, false, data.provider().getVanillaBlockTexture(Blocks.GOLD_BLOCK));
        basedOnTemplate(data, SMArtifacts.GOLDEN_GOBLET, false, data.provider().getVanillaBlockTexture(Blocks.GOLD_BLOCK));
        basedOnTemplate(data, SMArtifacts.FAMILIAR_CUBE, false);
        basedOnTemplate(data, SMArtifacts.STONE_IDOL, true, data.provider().getVanillaBlockTexture(Blocks.STONE));
        basedOnTemplate(data, SMArtifacts.FROG_IDOL, true, data.provider().getVanillaBlockTexture(Blocks.PACKED_MUD));
        ChromaticaBlockStateSmithTypes.CROSS_MODEL_BLOCK.act(data, SMArtifacts.DRIED_RED_FLOWER);
        ChromaticaBlockStateSmithTypes.CROSS_MODEL_BLOCK.act(data, SMArtifacts.DRIED_CYAN_FLOWER);
        ChromaticaBlockStateSmithTypes.POTTED_PLANT.act(data, SMArtifacts.POTTED_DRIED_RED_FLOWER);
        ChromaticaBlockStateSmithTypes.POTTED_PLANT.act(data, SMArtifacts.POTTED_DRIED_CYAN_FLOWER);
    }

    public static void createForBlockSet(ChromaticaBlockStateSystemData<SMBlockStateGen> data, SimpleBlockRegistrySet blockSet) {
        blockSet.getBlock(BlockPart.PLANKS_OR_BASE).ifPresent(block -> {
            ChromaticaBlockStateSmithTypes.FULL_BLOCK.act(data, block);
        });
        blockSet.getBlock(BlockPart.STAIRS).ifPresent(block -> {
            ChromaticaBlockStateSmithTypes.STAIRS_BLOCK.act(data, block);
        });
        blockSet.getBlock(BlockPart.SLAB).ifPresent(block -> {
            ChromaticaBlockStateSmithTypes.SLAB_BLOCK.act(data, block);
        });
        blockSet.getBlock(BlockPart.WALL).ifPresent(block -> {
            ChromaticaBlockStateSmithTypes.WALL_BLOCK.act(data, block);
        });
        blockSet.getBlock(BlockPart.PILLAR).ifPresent(block -> {
            ChromaticaBlockStateSmithTypes.ROTATED_PILLAR_BLOCK.act(data, block);
        });
        blockSet.getBlock(BlockPart.CHISELED).ifPresent(block -> {
            ChromaticaBlockStateSmithTypes.FULL_BLOCK.act(data, block);
        });
    }

    public static void createForWoodSet(ChromaticaBlockStateSystemData<SMBlockStateGen> data, WoodBlockRegistrySet blockSet) {
        ChromaticaBlockStateSmithTypes.FULL_BLOCK.act(data, blockSet.getPlanks());
        ChromaticaBlockStateSmithTypes.STAIRS_BLOCK.act(data, blockSet.getStairs());
        ChromaticaBlockStateSmithTypes.SLAB_BLOCK.act(data, blockSet.getSlab());

        ChromaticaBlockStateSmithTypes.ROTATED_PILLAR_BLOCK.act(data, blockSet.getLog());
        ChromaticaBlockStateSmithTypes.ROTATED_PILLAR_BLOCK.act(data, blockSet.getStrippedLog());

        ChromaticaBlockStateSmithTypes.WOOD_BLOCK.act(data, blockSet.getWood());
        ChromaticaBlockStateSmithTypes.WOOD_BLOCK.act(data, blockSet.getStrippedWood());

        ChromaticaBlockStateSmithTypes.PRESSURE_PLATE_BLOCK.act(data, blockSet.getPressurePlate());
        ChromaticaBlockStateSmithTypes.BUTTON_BLOCK.act(data, blockSet.getButton());

        ChromaticaBlockStateSmithTypes.TRAPDOOR_BLOCK.act(data, blockSet.getTrapdoor());
        ChromaticaBlockStateSmithTypes.DOOR_BLOCK.act(data, blockSet.getDoor());

        ChromaticaBlockStateSmithTypes.FENCE_BLOCK.act(data, blockSet.getFence());
        ChromaticaBlockStateSmithTypes.FENCE_GATE_BLOCK.act(data, blockSet.getFenceGate());

        ChromaticaBlockStateSmithTypes.CROSS_MODEL_BLOCK.act(data, blockSet.getSapling());
        ChromaticaBlockStateSmithTypes.POTTED_PLANT.act(data, blockSet.getPottedSaplingBlock());

        ChromaticaBlockStateSmithTypes.WOODEN_SIGN_BLOCK.act(data, blockSet.getSign().getLeft());
        ChromaticaBlockStateSmithTypes.WOODEN_SIGN_BLOCK.act(data, blockSet.getSign().getRight());
        ChromaticaBlockStateSmithTypes.WOODEN_SIGN_BLOCK.act(data, blockSet.getHangingSign().getLeft());
        ChromaticaBlockStateSmithTypes.WOODEN_SIGN_BLOCK.act(data, blockSet.getHangingSign().getRight());
    }

    //MOVETO ChromaticaBlockStateSystem && ChromaticaBlockStateSmith for adding a special property
    public static <T extends Comparable<T>> T getProperty(BlockState state, Property<T> property) {
        if (!state.hasProperty(property)) {
            throw new IllegalArgumentException("Block {" + state.getBlock() + "} does not contain given IntegerProperty: " + property.toString());
        }
        return state.getValue(property);
    }

    public static ChromaticaBlockStateSmith<AmberLayeredCauldronBlock> AMBER_CAULDRON = new ChromaticaBlockStateSmith<>(AmberLayeredCauldronBlock.class, ChromaticaItemModelSmithTypes.NO_DATAGEN, (block, provider) -> {
        provider.getVariantBuilder(block).forAllStates(blockState -> {
            int level = blockState.getValue(AmberLayeredCauldronBlock.LEVEL);
            String levelSuffix = switch (level) {
                case 1 -> "_level1";
                case 2 -> "_level2";
                case 3 -> "_full";
                default -> "";
            };

            ResourceLocation templateLoc = provider.getVanillaBlockTexture("template_cauldron" + levelSuffix);
            String modelName = provider.getBlockName(block) + levelSuffix;
            ResourceLocation cauldronLoc = provider.getVanillaBlockTexture(Blocks.CAULDRON);
            ResourceLocation contentTexture = provider.getBlockTexture("amber");

            ModelFile file = provider.models().withExistingParent(modelName, templateLoc)
                    .texture("bottom", cauldronLoc + "_bottom")
                    .texture("content", contentTexture)
                    .texture("inside", cauldronLoc + "_inner")
                    .texture("particle", cauldronLoc + "_side")
                    .texture("side", cauldronLoc + "_side")
                    .texture("top", cauldronLoc + "_top");


            return ConfiguredModel.builder().modelFile(file).build();
        });
    });

    private void basedOnTemplate(ChromaticaBlockStateSystemData<SMBlockStateGen> data, RegSupplier<Block> blockSupplier, String templateName, boolean directional, @Nullable ResourceLocation customParticle) {
        ChromaticaBlockStateSmith<Block> smith = new ChromaticaBlockStateSmith<>(Block.class, ChromaticaItemModelSmithTypes.NO_DATAGEN, (block, provider) -> {
            provider.getVariantBuilder(block).forAllStates(state -> {
                ResourceLocation templateLoc = provider.getBlockTexture("template_" + templateName);
                ResourceLocation baseTexture = provider.getBlockTexture(block);
                ModelFile file = models().withExistingParent(provider.getBlockName(block), templateLoc)
                        .texture("0", baseTexture)
                        .texture("1", customParticle != null ? customParticle : baseTexture);

                var builder = ConfiguredModel.builder();
                builder.modelFile(file);
                if (directional) {
                    builder.rotationY(((int) state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot() + 180) % 360);
                }
                return builder.build();
            });
        });

        smith.act(data, blockSupplier);
    }
    private void basedOnTemplate(ChromaticaBlockStateSystemData<SMBlockStateGen> data, RegSupplier<Block> blockSupplier, boolean directional, ResourceLocation customParticle) {
        basedOnTemplate(data, blockSupplier, data.provider().getBlockName(blockSupplier.get()), directional, customParticle);
    }

    private void basedOnTemplate(ChromaticaBlockStateSystemData<SMBlockStateGen> data, RegSupplier<Block> blockSupplier, boolean directional) {
        basedOnTemplate(data, blockSupplier, directional, null);
    }
}
