package com.mohgworks.sledsandskates.item;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public final class ModSounds {
    private ModSounds() {}

    /** The stone block's place sound (a heavy thunk) or hit sound (a clack). */
    public static SoundEvent stone(boolean place) {
        return (place ? SoundEvents.STONE.placeSound() : SoundEvents.STONE.hitSound())
                .map(Holder::value).orElse(SoundEvents.ITEM_PICKUP);
    }
}
