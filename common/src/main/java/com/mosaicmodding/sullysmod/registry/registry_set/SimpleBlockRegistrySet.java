package com.mosaicmodding.sullysmod.registry.registry_set;

import com.mosaicmodding.sullysmod.core.blocks.SMStairBlock;
import com.mosaicmodding.sullysmod.registry.properties.SMBlockProperties;
import com.mosaicmodding.sullysmod.registry.registry_set.context.BasicContext;
import com.mosaicmodding.sullysmod.registry.registry_set.system.AbstractOptionalBlockRegSet;
import com.mosaicmodding.sullysmod.registry.registry_set.system.BlockPart;
import com.mosaicmodding.sullysmod.registry.registry_set.system.BlockRegDescriptor;
import com.mosaicmodding.sullysmod.registry.registry_set.system.RegistrySetBuilder;
import dev.uraneptus.chromatica.ChromaticaBlockProperties;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.TabAdderHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.WallBlock;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

//TODO modify to make work like WoodBlockRegistrySet (with Builder etc)
public class SimpleBlockRegistrySet extends AbstractOptionalBlockRegSet<BasicContext> {
    private final EnumMap<BlockPart, RegSupplier<Block>> blocks = new EnumMap<>(BlockPart.class);
    private final RegSupplier<Block> baseIngredient; //Used for crafting
    private ResourceKey<CreativeModeTab> tab = CreativeModeTabs.BUILDING_BLOCKS;

    private SimpleBlockRegistrySet(String id, String feature, RegSupplier<Block> baseIngredient, Map<BlockPart, BlockRegDescriptor<BasicContext>> descriptors) {
        super(id, feature, new BasicContext());
        this.baseIngredient = baseIngredient;

        descriptors.forEach(this::registerWithItem);
    }

    public RegSupplier<Block> getBaseIngredient() {
        return baseIngredient;
    }

    public ResourceKey<CreativeModeTab> getTab() {
        return tab;
    }

    public void setTab(ResourceKey<CreativeModeTab> tab) {
        this.tab = tab;
    }

    public void addToTab(TabAdderHelper helper) {
        blockMap().values().forEach(b -> helper.add(this.tab, this.feature, b));
    }

    @Override
    public EnumMap<BlockPart, RegSupplier<Block>> blockMap() {
        return blocks;
    }

    public static class Builder implements RegistrySetBuilder<BasicContext, SimpleBlockRegistrySet, Builder> {
        private final EnumMap<BlockPart, BlockRegDescriptor<BasicContext>> descriptors = new EnumMap<>(BlockPart.class);
        private final String id;
        private final String feature;
        private final Supplier<ChromaticaBlockProperties> baseProperties;
        private final RegSupplier<Block> baseIngredient;


        public Builder(String id, String feature, @Nullable Supplier<ChromaticaBlockProperties> baseProperties, RegSupplier<Block> baseIngredient) {
            this.id = id;
            this.feature = feature;
            this.baseProperties = baseProperties == null ? SMBlockProperties::BRICKS_DEFAULT : baseProperties;
            this.baseIngredient = baseIngredient;

            add(BlockPart.PLANKS_OR_BASE, "%s_bricks", baseProperties, fixed(Block::new));
            add(BlockPart.STAIRS, "%s_bricks_stairs", baseProperties, fixed(SMStairBlock::new));
            add(BlockPart.SLAB, "%s_bricks_slab", baseProperties, fixed(SlabBlock::new));
            add(BlockPart.WALL, "%s_bricks_wall", wallProperties(), fixed(WallBlock::new));
            add(BlockPart.PILLAR, "%s_pillar", baseProperties, fixed(RotatedPillarBlock::new));
            add(BlockPart.CHISELED, "chiseled_%s", baseProperties, fixed(Block::new));
        }

        private Supplier<ChromaticaBlockProperties> wallProperties() {
            return () -> baseProperties.get().forceSolidOn();
        }

        @Override
        public EnumMap<BlockPart, BlockRegDescriptor<BasicContext>> getRegDescriptors() {
            return descriptors;
        }

        @Override
        public SimpleBlockRegistrySet build() {
            return new SimpleBlockRegistrySet(id, feature, baseIngredient, descriptors);
        }

        @Override
        public Builder self() {
            return this;
        }
    }
}
