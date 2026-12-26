package com.mosaicmodding.sullysmod.registry.registry_set;

import com.mosaicmodding.sullysmod.core.blocks.SMStairBlock;
import com.mosaicmodding.sullysmod.registry.properties.SMBlockProperties;
import com.mosaicmodding.sullysmod.registry.registry_set.context.WoodSetContext;
import com.mosaicmodding.sullysmod.registry.registry_set.system.AbstractBlockRegSet;
import com.mosaicmodding.sullysmod.registry.registry_set.system.BlockPart;
import com.mosaicmodding.sullysmod.registry.registry_set.system.BlockRegDescriptor;
import com.mosaicmodding.sullysmod.registry.registry_set.system.RegistrySetBuilder;
import dev.uraneptus.chromatica.ChromaticaBlockItemTagBundle;
import dev.uraneptus.chromatica.ChromaticaBlockProperties;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.moonlight.api.platform.TabAdderHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.PushReaction;
import org.apache.commons.lang3.tuple.Pair;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;

public class WoodBlockRegistrySet extends AbstractBlockRegSet<WoodSetContext> {
    private final RegSupplier<Block> planksBlock;
    private final RegSupplier<Block> strippedLogBlock;
    private final RegSupplier<Block> logBlock;
    private final RegSupplier<Block> strippedWoodBlock;
    private final RegSupplier<Block> woodBlock;
    private final RegSupplier<Block> pressurePlateBlock;
    private final RegSupplier<Block> buttonBlock;
    private final RegSupplier<Block> trapdoorBlock;
    private final RegSupplier<Block> doorBlock;
    private final RegSupplier<Block> stairsBlock;
    private final RegSupplier<Block> slabBlock;
    private final RegSupplier<Block> fenceBlock;
    private final RegSupplier<Block> fenceGateBlock;
    private final RegSupplier<Block> saplingBlock;
    private final RegSupplier<Block> pottedSaplingBlock;
    private final Pair<RegSupplier<Block>, RegSupplier<Block>> signBlock;
    private final Pair<RegSupplier<Block>, RegSupplier<Block>> hangingSignBlock;

    private final ChromaticaBlockItemTagBundle logsTagBundle;

    private ResourceKey<CreativeModeTab> blocksTab = CreativeModeTabs.BUILDING_BLOCKS;
    private ResourceKey<CreativeModeTab> signsTab = CreativeModeTabs.FUNCTIONAL_BLOCKS;
    private ResourceKey<CreativeModeTab> naturalsTab = CreativeModeTabs.NATURAL_BLOCKS;

    private WoodBlockRegistrySet(String id, String feature, WoodType type, Supplier<Block> sapling,
                                 int buttonTicksPressed, Map<BlockPart, BlockRegDescriptor<WoodSetContext>> descriptors) {
        super(id, feature, new WoodSetContext(type, buttonTicksPressed));
        this.logsTagBundle = createTag("logs");

        planksBlock = registerWithItem(descriptors.get(BlockPart.PLANKS_OR_BASE));
        strippedLogBlock = registerWithItem(withLogsTag(descriptors.get(BlockPart.STRIPPED_LOG)));
        logBlock = registerWithItem(withLogsTag(descriptors.get(BlockPart.LOG)));
        strippedWoodBlock = registerWithItem(withLogsTag(descriptors.get(BlockPart.STRIPPED_WOOD)));
        woodBlock = registerWithItem(withLogsTag(descriptors.get(BlockPart.WOOD)));

        pressurePlateBlock = registerWithItem(descriptors.get(BlockPart.PRESSURE_PLATE));
        buttonBlock = registerWithItem(descriptors.get(BlockPart.BUTTON));
        trapdoorBlock = registerWithItem(descriptors.get(BlockPart.TRAPDOOR));
        doorBlock = registerWithItem(descriptors.get(BlockPart.DOOR));
        stairsBlock = registerWithItem(descriptors.get(BlockPart.STAIRS));
        slabBlock = registerWithItem(descriptors.get(BlockPart.SLAB));
        fenceBlock = registerWithItem(descriptors.get(BlockPart.FENCE));
        fenceGateBlock = registerWithItem(descriptors.get(BlockPart.FENCE_GATE));

        saplingBlock = RegHelper.registerBlockWithItem(path(name("%s_sapling")), sapling);
        pottedSaplingBlock = RegHelper.registerBlock(path(name("potted_%s_sapling")),
                () -> PlatHelper.newFlowerPot(() -> (FlowerPotBlock) Blocks.FLOWER_POT, this.saplingBlock, SMBlockProperties.FLOWER_POT()));

        var standingSign = registerWithoutItem(descriptors.get(BlockPart.SIGN));
        var wallSignDescriptor = descriptors.get(BlockPart.WALL_SIGN).withProperties(
                () -> descriptors.get(BlockPart.WALL_SIGN).properties().get().dropsLike(standingSign.get()));
        var wallSign = registerWithoutItem(wallSignDescriptor);
        RegHelper.registerItem(path(name("%s_sign")), () -> new SignItem(new Item.Properties(), standingSign.get(), wallSign.get()));
        this.signBlock = Pair.of(standingSign, wallSign);

        var hangingSign = registerWithoutItem(descriptors.get(BlockPart.HANGING_SIGN));
        var wallHangingSignDescriptor = descriptors.get(BlockPart.WALL_HANGING_SIGN).withProperties(
                () -> descriptors.get(BlockPart.WALL_HANGING_SIGN).properties().get().dropsLike(hangingSign.get()));
        var wallHangingSign = registerWithoutItem(wallHangingSignDescriptor);
        RegHelper.registerItem(path(name("%s_hanging_sign")),
                () -> new HangingSignItem(hangingSign.get(), wallHangingSign.get(), new Item.Properties()));
        this.hangingSignBlock = Pair.of(hangingSign, wallHangingSign);
    }

    private BlockRegDescriptor<WoodSetContext> withLogsTag(BlockRegDescriptor<WoodSetContext> descriptor) {
        return descriptor.withProperties(() -> descriptor.properties().get().addTag(logsTagBundle.blockTag()));
    }

    @Override
    public void addToTab(TabAdderHelper helper) {
        helper.after(Items.CHERRY_BUTTON, this.blocksTab, this.feature, logBlock, woodBlock, strippedLogBlock,
                strippedWoodBlock, planksBlock, stairsBlock, slabBlock, fenceBlock, fenceGateBlock,
                doorBlock, trapdoorBlock, pressurePlateBlock, buttonBlock);
        helper.after(Items.CHERRY_LOG, this.naturalsTab, this.feature, logBlock);
        helper.after(Items.CHERRY_SAPLING, this.naturalsTab, this.feature, saplingBlock);
        helper.after(Items.CHERRY_HANGING_SIGN, this.signsTab, this.feature, signBlock.getLeft(), hangingSignBlock.getLeft());
    }

    public void bindSignsToBE(RegHelper.ExtraBEStatesEvent event) {
        event.addBlocks(BlockEntityType.SIGN, signBlock.getLeft().get(), signBlock.getRight().get());
        event.addBlocks(BlockEntityType.HANGING_SIGN, hangingSignBlock.getLeft().get(), hangingSignBlock.getRight().get());
    }

    public void setBlocksTab(ResourceKey<CreativeModeTab> tab) {
        this.blocksTab = tab;
    }

    public void setSignsTab(ResourceKey<CreativeModeTab> tab) {
        this.signsTab = tab;
    }

    public void setNaturalsTab(ResourceKey<CreativeModeTab> tab) {
        this.naturalsTab = tab;
    }

    public RegSupplier<Block> getPlanks() {
        return planksBlock;
    }

    public RegSupplier<Block> getStrippedLog() {
        return strippedLogBlock;
    }

    public RegSupplier<Block> getLog() {
        return logBlock;
    }

    public RegSupplier<Block> getStrippedWood() {
        return strippedWoodBlock;
    }

    public RegSupplier<Block> getWood() {
        return woodBlock;
    }

    public RegSupplier<Block> getPressurePlate() {
        return pressurePlateBlock;
    }

    public RegSupplier<Block> getButton() {
        return buttonBlock;
    }

    public RegSupplier<Block> getTrapdoor() {
        return trapdoorBlock;
    }

    public RegSupplier<Block> getDoor() {
        return doorBlock;
    }

    public RegSupplier<Block> getStairs() {
        return stairsBlock;
    }

    public RegSupplier<Block> getSlab() {
        return slabBlock;
    }

    public RegSupplier<Block> getFence() {
        return fenceBlock;
    }

    public RegSupplier<Block> getFenceGate() {
        return fenceGateBlock;
    }

    public RegSupplier<Block> getSapling() {
        return saplingBlock;
    }

    public RegSupplier<Block> getPottedSaplingBlock() {
        return pottedSaplingBlock;
    }

    public ChromaticaBlockItemTagBundle getLogsTagBundle() {
        return logsTagBundle;
    }

    public Pair<RegSupplier<Block>, RegSupplier<Block>> getSign() {
        return signBlock;
    }

    public Pair<RegSupplier<Block>, RegSupplier<Block>> getHangingSign() {
        return hangingSignBlock;
    }
    
    public static class Builder implements RegistrySetBuilder<WoodSetContext, WoodBlockRegistrySet, Builder> {
        private final EnumMap<BlockPart, BlockRegDescriptor<WoodSetContext>> descriptors = new EnumMap<>(BlockPart.class);
        private final Supplier<ChromaticaBlockProperties> baseProperties;
        private final String id;
        private final String feature;
        private final WoodType woodType;
        private final Supplier<Block> sapling;
        private int buttonTicksPressed = 30;

        public Builder(String id, String feature, WoodType type, Supplier<ChromaticaBlockProperties> baseProperties, Supplier<Block> sapling) {
            this.id = id;
            this.feature = feature;
            this.woodType = type;
            this.baseProperties = baseProperties;
            this.sapling = sapling;
            add(BlockPart.PLANKS_OR_BASE, "%s_planks", baseProperties, fixed(Block::new));
            add(BlockPart.STRIPPED_LOG, "stripped_%s_log", baseProperties, fixed(RotatedPillarBlock::new));
            add(BlockPart.LOG, "%s_log", baseProperties, fixed(RotatedPillarBlock::new));
            add(BlockPart.STRIPPED_WOOD, "stripped_%s_wood", baseProperties, fixed(RotatedPillarBlock::new));
            add(BlockPart.WOOD, "%s_wood", baseProperties, fixed(RotatedPillarBlock::new));
            add(BlockPart.PRESSURE_PLATE, "%s_planks_pressure_plate", pressurePlateProperties(), context ->
                    properties -> new PressurePlateBlock(context.woodType().setType(), properties));
            add(BlockPart.BUTTON, "%s_planks_button", buttonProperties(), context ->
                    properties -> new ButtonBlock(context.woodType().setType(), context.buttonTicksPressed(), properties));
            add(BlockPart.TRAPDOOR, "%s_trapdoor", trapdoorProperties(), context ->
                    properties -> new TrapDoorBlock(context.woodType().setType(), properties));
            add(BlockPart.DOOR, "%s_door", doorProperties(), context ->
                    properties -> new DoorBlock(context.woodType().setType(), properties));
            add(BlockPart.STAIRS, "%s_planks_stairs", baseProperties, fixed(SMStairBlock::new));
            add(BlockPart.SLAB, "%s_planks_slab", baseProperties, fixed(SlabBlock::new));
            add(BlockPart.FENCE, "%s_planks_fence", baseProperties, fixed(FenceBlock::new));
            add(BlockPart.FENCE_GATE, "%s_planks_fence_gate", baseProperties, context ->
                    properties -> new FenceGateBlock(context.woodType(), properties));

            var signProperties = signProperties();
            add(BlockPart.SIGN, "%s_sign", signProperties, context -> properties -> new StandingSignBlock(context.woodType(), properties));
            add(BlockPart.WALL_SIGN, "%s_wall_sign", signProperties, context -> properties -> new WallSignBlock(context.woodType(), properties));
            add(BlockPart.HANGING_SIGN, "%s_hanging_sign", signProperties, context -> properties -> new CeilingHangingSignBlock(context.woodType(), properties));
            add(BlockPart.WALL_HANGING_SIGN, "%s_wall_hanging_sign", signProperties, context -> properties -> new WallHangingSignBlock(context.woodType(), properties));
        }

        private Supplier<ChromaticaBlockProperties> pressurePlateProperties() {
            return () -> baseProperties.get().forceSolidOn().noCollission().pushReaction(PushReaction.DESTROY).strength(0.5F);
        }

        private Supplier<ChromaticaBlockProperties> buttonProperties() {
            return () -> baseProperties.get().noCollission().strength(0.5F).pushReaction(PushReaction.DESTROY);
        }

        private Supplier<ChromaticaBlockProperties> trapdoorProperties() {
            return () -> baseProperties.get().setCutout().noOcclusion().isValidSpawn(SMBlockProperties::never).strength(3.0F);
        }

        private Supplier<ChromaticaBlockProperties> doorProperties() {
            return () -> baseProperties.get().setCutout();
        }

        private Supplier<ChromaticaBlockProperties> signProperties() {
            return () -> baseProperties.get().forceSolidOn().noCollission().strength(1.0F);
        }

        public Builder modifyButtonPressedTicks(int buttonTicksPressed) {
            this.buttonTicksPressed = buttonTicksPressed;
            return this;
        }

        @Override
        public EnumMap<BlockPart, BlockRegDescriptor<WoodSetContext>> getRegDescriptors() {
            return descriptors;
        }

        @Override
        public WoodBlockRegistrySet build() {
            return new WoodBlockRegistrySet(id, feature, woodType, sapling, buttonTicksPressed, new EnumMap<>(getRegDescriptors()));
        }

        @Override
        public Builder self() {
            return this;
        }
    }
}
