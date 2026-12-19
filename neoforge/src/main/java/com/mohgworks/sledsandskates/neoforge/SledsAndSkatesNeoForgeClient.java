package com.mohgworks.sledsandskates.neoforge;

import com.mohgworks.sledsandskates.SledsAndSkates;
import com.mohgworks.sledsandskates.client.ModClient;
import com.mohgworks.sledsandskates.item.ModItems;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@Mod(value = SledsAndSkates.MOD_ID, dist = Dist.CLIENT)
public class SledsAndSkatesNeoForgeClient {
    public SledsAndSkatesNeoForgeClient(IEventBus modBus) {
        modBus.addListener(SledsAndSkatesNeoForgeClient::registerRenderers);
        modBus.addListener(SledsAndSkatesNeoForgeClient::addLayers);
        modBus.addListener((RegisterColorHandlersEvent.Item event) -> event.register(ModClient::curlingStoneColor, ModItems.CURLING_STONE));
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ModClient.registerEntityRenderers(new ModClient.Registrar() {
            @Override
            public <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                event.registerEntityRenderer(type, provider);
            }
        });
    }

    private static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (EntityType<?> type : event.getEntityTypes()) {
            addBlades(event.getRenderer(type));
        }
        for (PlayerSkin.Model skin : event.getSkins()) {
            addBlades(event.getSkin(skin));
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void addBlades(EntityRenderer<?> renderer) {
        if (renderer instanceof LivingEntityRenderer living) {
            RenderLayer layer = ModClient.bladeLayerFor(living);
            if (layer != null) living.addLayer(layer);
        }
    }
}
