package com.mohgworks.sledsandskates.fabric;

import com.mohgworks.sledsandskates.Common;
import com.mohgworks.sledsandskates.SledsAndSkates;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class SledsAndSkatesFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        SledsAndSkates.register();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Common.TAB_KEY, FabricItemGroup.builder()
                .title(Common.TAB_TITLE)
                .icon(Common::tabIcon)
                .displayItems((parameters, output) -> Common.fillTab(output::accept))
                .build());
    }
}
