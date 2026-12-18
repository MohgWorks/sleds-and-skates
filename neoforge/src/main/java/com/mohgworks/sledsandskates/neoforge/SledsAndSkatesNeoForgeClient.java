package com.mohgworks.sledsandskates.neoforge;

import com.mohgworks.sledsandskates.SledsAndSkates;
import com.mohgworks.sledsandskates.client.ModClient;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.PlayerModelType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(value = SledsAndSkates.MOD_ID, dist = Dist.CLIENT)
public class SledsAndSkatesNeoForgeClient {
    public SledsAndSkatesNeoForgeClient(IEventBus modBus) {
        modBus.addListener((RegisterEvent event) -> {
            if (event.getRegistryKey().equals(ClientRegistries.ENTITY_RENDERER)) {
                ModClient.registerEntityRenderers((id, provider) -> event.register(ClientRegistries.ENTITY_RENDERER, id, () -> provider));
            }
        });
        modBus.addListener(SledsAndSkatesNeoForgeClient::addLayers);
    }

    private static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (EntityType<?> type : event.getEntityTypes()) {
            addBlades(event.getRenderer(type));
        }
        for (PlayerModelType skin : event.getSkins()) {
            addBlades(event.getPlayerRenderer(skin));
            addBlades(event.getMannequinRenderer(skin));
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void addBlades(EntityRenderer<?, ?> renderer) {
        if (renderer instanceof LivingEntityRenderer living) {
            RenderLayer layer = ModClient.bladeLayerFor(living);
            if (layer != null) living.addLayer(layer);
        }
    }
}
