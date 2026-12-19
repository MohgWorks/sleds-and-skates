package com.mohgworks.sledsandskates.fabric;

import com.mohgworks.sledsandskates.client.ModClient;
import com.mohgworks.sledsandskates.item.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class SledsAndSkatesFabricClient implements ClientModInitializer {
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public void onInitializeClient() {
        ModClient.registerEntityRenderers(new ModClient.Registrar() {
            @Override
            public <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                EntityRendererRegistry.register((EntityType) type, (EntityRendererProvider) provider);
            }
        });
        ColorProviderRegistry.ITEM.register(ModClient::curlingStoneColor, ModItems.CURLING_STONE);
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            RenderLayer layer = ModClient.bladeLayerFor(renderer);
            if (layer != null) helper.register(layer);
        });
    }
}
