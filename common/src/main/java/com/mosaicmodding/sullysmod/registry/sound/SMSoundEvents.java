package com.mosaicmodding.sullysmod.registry.sound;

import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.minecraft.sounds.SoundEvent;

import java.util.function.Supplier;

import static com.mosaicmodding.sullysmod.core.SMUtils.path;

public class SMSoundEvents {

    //Entity
    public static final RegSupplier<SoundEvent> BOULDERING_ZOMBIE_AMBIENT = RegHelper.registerSound(path("entity.bouldering_zombie.ambient"));
    public static final RegSupplier<SoundEvent> BOULDERING_ZOMBIE_HURT = RegHelper.registerSound(path("entity.bouldering_zombie.hurt"));
    public static final RegSupplier<SoundEvent> BOULDERING_ZOMBIE_DEATH = RegHelper.registerSound(path("entity.bouldering_zombie.death"));

    public static final RegSupplier<SoundEvent> MAULED_AMBIENT = RegHelper.registerSound(path("entity.mauled.ambient"));
    public static final RegSupplier<SoundEvent> MAULED_HURT = RegHelper.registerSound(path("entity.mauled.hurt"));
    public static final RegSupplier<SoundEvent> MAULED_DEATH = RegHelper.registerSound(path("entity.mauled.death"));
    public static final RegSupplier<SoundEvent> MAULED_STEP = RegHelper.registerSound(path("entity.mauled.step"));
    public static final RegSupplier<SoundEvent> MAULED_SHED = RegHelper.registerSound(path("entity.mauled.shed"));

    public static final RegSupplier<SoundEvent> LANTERNFISH_FLOP = RegHelper.registerSound(path("entity.lanternfish.flop"));
    public static final RegSupplier<SoundEvent> LANTERNFISH_HURT = RegHelper.registerSound(path("entity.lanternfish.hurt"));
    public static final RegSupplier<SoundEvent> LANTERNFISH_DEATH = RegHelper.registerSound(path("entity.lanternfish.death"));

    public static final RegSupplier<SoundEvent> PIRANHA_FLOP = RegHelper.registerSound(path("entity.piranha.flop"));
    public static final RegSupplier<SoundEvent> PIRANHA_HURT = RegHelper.registerSound(path("entity.piranha.hurt"));
    public static final RegSupplier<SoundEvent> PIRANHA_DEATH = RegHelper.registerSound(path("entity.piranha.death"));

    public static final RegSupplier<SoundEvent> THROWING_KNIFE_HIT = RegHelper.registerSound(path("item.throwing_knife.hit"));
    public static final RegSupplier<SoundEvent> THROWING_KNIFE_HIT_GROUND = RegHelper.registerSound(path("item.throwing_knife.hit_ground"));
    public static final RegSupplier<SoundEvent> THROWING_KNIFE_THROW = RegHelper.registerSound(path("item.throwing_knife.throw"));

    //Items
    public static final RegSupplier<SoundEvent> BROKEN_BOTTLE_SHATTERS = RegHelper.registerSound(path("item.broken_bottle.shatter"));


    public static RegSupplier<SoundEvent> register(SoundEvent soundEvent) {
        return RegHelper.registerSound(soundEvent.getLocation(), () -> soundEvent);
    }

    public static void init() {
        SMBlockSoundEvents.init();
    }
}
