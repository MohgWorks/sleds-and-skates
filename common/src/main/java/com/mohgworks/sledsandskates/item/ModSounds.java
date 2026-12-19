package com.mohgworks.sledsandskates.item;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.SoundType;

public final class ModSounds {
    private ModSounds() {}

    /** The stone block's place sound (a heavy thunk) or hit sound (a clack). */
    public static SoundEvent stone(boolean place) {
        return place ? SoundType.STONE.getPlaceSound() : SoundType.STONE.getHitSound();
    }
}
