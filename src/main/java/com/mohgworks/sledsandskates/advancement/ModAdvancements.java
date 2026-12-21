package com.mohgworks.sledsandskates.advancement;

import com.mohgworks.sledsandskates.SledsAndSkates;
import net.minecraft.advancements.Advancement;
import net.minecraft.server.level.ServerPlayer;

/** Our advancements use the "impossible" trigger and are granted from code when the feat happens. */
public final class ModAdvancements {
    public static final String DOWNHILL = "downhill_from_here";
    public static final String TRIPLE_SPIN = "triple_spin";
    public static final String BUTTON = "on_the_button";

    private ModAdvancements() {}

    public static void award(ServerPlayer player, String name) {
        Advancement advancement = player.server.getAdvancements().getAdvancement(SledsAndSkates.id(name));
        if (advancement != null && !player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            player.getAdvancements().award(advancement, "done");
        }
    }
}
