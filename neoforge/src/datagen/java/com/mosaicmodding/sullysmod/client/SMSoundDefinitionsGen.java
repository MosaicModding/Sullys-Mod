package com.mosaicmodding.sullysmod.client;

import com.mosaicmodding.sullysmod.SullysMod;
import com.mosaicmodding.sullysmod.registry.sound.SMBlockSoundEvents;
import com.mosaicmodding.sullysmod.registry.sound.SMSoundEvents;
import dev.uraneptus.chromatica_sound.ChromaticaBlockSoundEventSystem;
import dev.uraneptus.chromatica_sound.ChromaticaSoundEventSystem;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class SMSoundDefinitionsGen extends ChromaticaBlockSoundEventSystem {

    public SMSoundDefinitionsGen(PackOutput packOutput, ExistingFileHelper existingFileHelper) {
        super(packOutput, SullysMod.ID, existingFileHelper);
    }

    @Override
    public void registerSounds() {
        //Entities
        add(SMSoundEvents.BOULDERING_ZOMBIE_AMBIENT, d -> d.with(allSounds(mc("mob/zombie/say"))));
        add(SMSoundEvents.BOULDERING_ZOMBIE_HURT, d -> d.with(allSounds(mc("mob/zombie/hurt"))));
        add(SMSoundEvents.BOULDERING_ZOMBIE_DEATH, d -> d.with(sound(mc("mob/zombie/death"))));

        add(SMSoundEvents.MAULED_AMBIENT, d -> d.with(allSounds(mc("mob/skeleton/say"))));
        add(SMSoundEvents.MAULED_HURT, d -> d.with(allSounds(mc("mob/skeleton/hurt"))));
        add(SMSoundEvents.MAULED_DEATH, d -> d.with(sound(mc("mob/skeleton/death"))));
        add(SMSoundEvents.MAULED_STEP, d -> d.with(allSounds(mc("mob/skeleton/step"))).subtitle("block.generic.footsteps"));
        add(SMSoundEvents.MAULED_SHED, d -> d.with(sound("entity/mauled/shed")));

        add(SMSoundEvents.LANTERNFISH_FLOP, d -> d.with(allSounds(mc("entity/fish/flop"), s -> s.volume(0.3F))));
        add(SMSoundEvents.LANTERNFISH_HURT, d -> d.with(allSounds(mc("entity/fish/hurt"))));
        add(SMSoundEvents.LANTERNFISH_DEATH, d -> d.with(allSounds(mc("entity/fish/hurt"))));

        add(SMSoundEvents.PIRANHA_FLOP, d -> d.with(allSounds(mc("entity/fish/flop"), s -> s.volume(0.3F))));
        add(SMSoundEvents.PIRANHA_HURT, d -> d.with(allSounds(mc("entity/fish/hurt"))));
        add(SMSoundEvents.PIRANHA_DEATH, d -> d.with(allSounds(mc("entity/fish/hurt"))));

        add(SMSoundEvents.THROWING_KNIFE_HIT, d -> d.with(allSounds("item/throwing_knife/hit")));
        add(SMSoundEvents.THROWING_KNIFE_HIT_GROUND, d -> d.with(allSounds("item/throwing_knife/hit")));
        add(SMSoundEvents.THROWING_KNIFE_THROW, d -> d.with(allSounds("item/throwing_knife/throw")));

        //Blocks
        add(SMBlockSoundEvents.PETRIFIED_WOOD, "block/petrified_wood");

        //Items
        add(SMSoundEvents.BROKEN_BOTTLE_SHATTERS, d -> d.with(allSounds(mc("random/glass"), s -> s.pitch(1.3F))));
    }

    private String mc(String path) {
        return "minecraft:" + path;
    }
}
