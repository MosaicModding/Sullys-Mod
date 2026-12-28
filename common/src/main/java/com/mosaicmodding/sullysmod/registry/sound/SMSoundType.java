package com.mosaicmodding.sullysmod.registry.sound;

import com.mosaicmodding.sullysmod.core.SMUtils;
import dev.uraneptus.chromatica.sound.RegistryReadyBlockSoundType;

public class SMSoundType extends RegistryReadyBlockSoundType {

    public SMSoundType(String name) {
        super(SMSoundEvents::register, SMUtils::path, name);
    }

    public SMSoundType(String name, float volume, float pitch) {
        super(SMSoundEvents::register, SMUtils::path, name, volume, pitch);
    }
}
