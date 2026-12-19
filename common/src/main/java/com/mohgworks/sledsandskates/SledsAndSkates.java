package com.mohgworks.sledsandskates;

import com.mohgworks.sledsandskates.block.ModBlocks;
import com.mohgworks.sledsandskates.entity.ModEntities;
import com.mohgworks.sledsandskates.item.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public final class SledsAndSkates {
    public static final String MOD_ID = "sledsandskates";
    public static final Logger LOGGER = LogUtils.getLogger();
    private static boolean registered;

    private SledsAndSkates() {}

    /**
     * Registers everything into the vanilla registries. Fabric calls this from its initializer;
     * NeoForge calls it from the first RegisterEvent, while the registries are open.
     * Entity types go first because the sled items point at them.
     */
    public static void register() {
        if (registered) return;
        registered = true;
        ModEntities.register();
        ModBlocks.register();
        ModItems.register();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
