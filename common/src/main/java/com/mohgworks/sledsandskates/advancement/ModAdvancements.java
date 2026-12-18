package com.mohgworks.sledsandskates.advancement;

import com.mohgworks.sledsandskates.SledsAndSkates;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;

/** Our advancements use the "impossible" trigger and are granted from code when the feat happens. */
public final class ModAdvancements {
    public static final String DOWNHILL = "downhill_from_here";
    public static final String THIN_ICE = "thin_ice";
    public static final String TRIPLE_SPIN = "triple_spin";
    public static final String BUTTON = "on_the_button";

    private ModAdvancements() {}

    public static void award(ServerPlayer player, String name) {
        AdvancementHolder holder = player.level().getServer().getAdvancements().get(SledsAndSkates.id(name));
        if (holder != null && !player.getAdvancements().getOrStartProgress(holder).isDone()) {
            player.getAdvancements().award(holder, "done");
        }
    }
}
