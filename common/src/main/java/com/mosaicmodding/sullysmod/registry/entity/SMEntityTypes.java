package com.mosaicmodding.sullysmod.registry.entity;

import com.mosaicmodding.sullysmod.content.lanternfish.LanternfishEntity;
import com.mosaicmodding.sullysmod.content.piranha.PiranhaEntity;
import com.mosaicmodding.sullysmod.content.piranha.ThrownThrowingKnifeEntity;
import com.mosaicmodding.sullysmod.content.undead_variants.BoulderingZombieEntity;
import com.mosaicmodding.sullysmod.content.undead_variants.MauledEntity;
import com.mosaicmodding.sullysmod.core.config.SMCommonConfig;
import com.mosaicmodding.sullysmod.core.events.BiomeSpawnAdditionEvent;
import com.mosaicmodding.sullysmod.registry.SMTags;
import net.mehvahdjukaar.moonlight.api.misc.EventCalled;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.function.Function;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;

public class SMEntityTypes {

    public static final RegSupplier<EntityType<BoulderingZombieEntity>> BOULDERING_ZOMBIE = register("bouldering_zombie", BoulderingZombieEntity::new, MobCategory.MONSTER, 0.6F, 1.95F);
    public static final RegSupplier<EntityType<MauledEntity>> MAULED = register("mauled", MauledEntity::new, MobCategory.MONSTER, 0.6F, 1.95F);
    public static final RegSupplier<EntityType<LanternfishEntity>> LANTERNFISH = register("lanternfish", LanternfishEntity::new, MobCategory.UNDERGROUND_WATER_CREATURE, 0.5F, 0.3F);
    public static final RegSupplier<EntityType<PiranhaEntity>> PIRANHA = register("piranha", PiranhaEntity::new, MobCategory.WATER_AMBIENT, 0.65F, 0.4F);

    public static final RegSupplier<EntityType<ThrownThrowingKnifeEntity>> THROWN_THROWING_KNIFE = register("thrown_throwing_knife", ThrownThrowingKnifeEntity::new, MobCategory.MISC, 0.5F, 0.5F);

    @EventCalled
    public static void registerAttributes(RegHelper.AttributeEvent event) {
        event.register(BOULDERING_ZOMBIE.get(), BoulderingZombieEntity.createAttributes());
        event.register(LANTERNFISH.get(), LanternfishEntity.createAttributes());
        event.register(MAULED.get(), MauledEntity.createAttributes());
        event.register(PIRANHA.get(), PiranhaEntity.createAttributes());
    }

    @EventCalled
    public static void registerSpawnPlacements(RegHelper.SpawnPlacementEvent event) {
        event.register(BOULDERING_ZOMBIE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BoulderingZombieEntity::checkBoulderingZombieSpawnRules);
        event.register(LANTERNFISH.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, LanternfishEntity::checkLanternfishSpawnRules);
        event.register(MAULED.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, MauledEntity::checkMauledSpawnRules);
        event.register(PIRANHA.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, PiranhaEntity::checkPiranhaSpawnRules);
    }

    public static void registerBiomeSpawnAdditions(BiomeSpawnAdditionEvent event) {
        event.register(SMTags.Biomes.BOULDERING_ZOMBIE_SPAWN_IN, BOULDERING_ZOMBIE.get(), 100, 4, 6, SMCommonConfig.BOULDERING_ZOMBIE.getSecond());
        event.register(SMTags.Biomes.LANTERNFISH_SPAWN_IN, LANTERNFISH.get(), 15, 4, 6, SMCommonConfig.LANTERNFISH.getSecond());
        event.register(SMTags.Biomes.MAULED_SPAWN_IN, MAULED.get(), 100, 2, 4, SMCommonConfig.MAULED.getSecond());
        event.register(SMTags.Biomes.PIRANHA_SPAWN_IN, PIRANHA.get(), 10, 2, 5, SMCommonConfig.PIRANHA.getSecond());
    }

    public static <T extends Entity> RegSupplier<EntityType<T>> register(String name, EntityType.EntityFactory<T> factory, MobCategory category, float width, float height) {
        return register(name, factory, category, width, height, builder -> builder);
    }

    public static <T extends Entity> RegSupplier<EntityType<T>> register(String name, EntityType.EntityFactory<T> factory, MobCategory category, float width, float height, Function<EntityType.Builder<T>, EntityType.Builder<T>> additional) {
        var builder = EntityType.Builder.of(factory, category);
        builder.sized(width, height);
        return RegHelper.registerEntityType(path(name), additional.apply(builder));
    }

    public static void init() {
        RegHelper.addAttributeRegistration(SMEntityTypes::registerAttributes);
        RegHelper.addSpawnPlacementsRegistration(SMEntityTypes::registerSpawnPlacements);
    }
}
