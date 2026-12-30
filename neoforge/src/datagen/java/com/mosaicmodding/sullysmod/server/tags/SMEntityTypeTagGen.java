package com.mosaicmodding.sullysmod.server.tags;

import com.mosaicmodding.sullysmod.SullysMod;
import com.mosaicmodding.sullysmod.registry.entity.SMEntityTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

import static com.mosaicmodding.sullysmod.registry.SMTags.Entities.*;

public class SMEntityTypeTagGen extends EntityTypeTagsProvider {

    public SMEntityTypeTagGen(PackOutput output, CompletableFuture<HolderLookup.Provider> provider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, provider, SullysMod.ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        //Vanilla
        this.tag(EntityTypeTags.ZOMBIES).add(SMEntityTypes.BOULDERING_ZOMBIE.get());
        //tag(EntityTypeTags.IMPACT_PROJECTILES).add(SMEntityTypes.THROWN_THROWING_KNIFE.get());
        
        //Common
        tag(FISHES).add(
                SMEntityTypes.LANTERNFISH.get(),
                SMEntityTypes.PIRANHA.get()
        );
        
        
        //Mod
        this.tag(SPAWN_IN_AMBER).add(
                EntityType.BEE,
                EntityType.SPIDER,
                EntityType.CAVE_SPIDER,
                EntityType.SILVERFISH
                //SMEntityTypes.JUNGLE_SPIDER.get()
        );
        
        tag(SCARES_TORTOISES).add(
                //Undead
                EntityType.ZOMBIE,
                EntityType.ZOMBIE_VILLAGER,
                EntityType.DROWNED,
                EntityType.HUSK,
                EntityType.SKELETON,
                EntityType.STRAY,
                EntityType.WITHER_SKELETON,
                EntityType.PHANTOM,
                EntityType.SKELETON_HORSE,
                EntityType.WITHER,
                EntityType.ZOGLIN,
                EntityType.ZOMBIE_HORSE,
                EntityType.ZOMBIFIED_PIGLIN,

                //Illager
                EntityType.PILLAGER,
                EntityType.VINDICATOR,
                EntityType.EVOKER,
                EntityType.ILLUSIONER,
                EntityType.RAVAGER,
                EntityType.EVOKER_FANGS,
                EntityType.VEX
        );
        tag(ATTACKS_BABY_TORTOISES).add(
                EntityType.ZOMBIE,
                EntityType.ZOMBIE_VILLAGER,
                EntityType.HUSK,
                EntityType.DROWNED,
                EntityType.SKELETON,
                EntityType.STRAY,
                EntityType.WITHER_SKELETON,
                EntityType.OCELOT,
                EntityType.WOLF,
                EntityType.CAT
        );

        tag(CANNOT_BOUNCE).add(
                EntityType.SMALL_FIREBALL,
                EntityType.FIREBALL,
                EntityType.DRAGON_FIREBALL,
                EntityType.SHULKER_BULLET,
                EntityType.WITHER_SKULL,
                EntityType.FISHING_BOBBER
        ).addOptional(ResourceLocation.fromNamespaceAndPath("botania", "mana_burst"));

        tag(CANNOT_BE_FLUNG).add(
                EntityType.SMALL_FIREBALL,
                EntityType.FIREBALL,
                EntityType.DRAGON_FIREBALL,
                EntityType.SHULKER_BULLET,
                EntityType.WITHER_SKULL,
                EntityType.FISHING_BOBBER
        ).addOptional(ResourceLocation.fromNamespaceAndPath("botania", "mana_burst"));

        tag(IS_LIVING_INORGANIC).add(
                EntityType.IRON_GOLEM,
                EntityType.SKELETON,
                EntityType.SKELETON_HORSE,
                EntityType.ALLAY,
                EntityType.STRAY,
                EntityType.VEX,
                EntityType.WITHER,
                EntityType.WITHER_SKELETON
        );
        tag(PIRANHA_ALWAYS_ATTACKS).add(
                EntityType.BAT,
                EntityType.BEE,
                EntityType.CHICKEN,
                EntityType.COD,
                EntityType.ENDERMITE,
                EntityType.SALMON,
                EntityType.PUFFERFISH,
                EntityType.RABBIT,
                EntityType.SILVERFISH,
                EntityType.TADPOLE,
                EntityType.TROPICAL_FISH
        );
    }
}
