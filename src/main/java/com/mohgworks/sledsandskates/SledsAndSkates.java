package com.mohgworks.sledsandskates;

import com.mohgworks.sledsandskates.block.ModBlocks;
import com.mohgworks.sledsandskates.client.ModClient;
import com.mohgworks.sledsandskates.entity.ModEntities;
import com.mohgworks.sledsandskates.item.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;

@Mod(SledsAndSkates.MOD_ID)
public final class SledsAndSkates {
    public static final String MOD_ID = "sledsandskates";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SledsAndSkates() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(EventPriority.HIGHEST, SledsAndSkates::register);
        if (FMLEnvironment.dist == Dist.CLIENT) ModClient.init(modBus);
    }

    /** Sled items look their entity type up lazily, since Forge registers items before entity types. */
    private static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> ModBlocks.register(helper));
        event.register(Registries.ITEM, helper -> ModItems.register(helper));
        event.register(Registries.ENTITY_TYPE, helper -> ModEntities.register(helper));
        event.register(Registries.CREATIVE_MODE_TAB, helper -> helper.register(id("sledsandskates"), CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.sledsandskates"))
                .icon(() -> new ItemStack(ModItems.ICE_SKATES))
                .displayItems((parameters, output) -> ModItems.ALL.forEach(output::accept))
                .build()));
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
