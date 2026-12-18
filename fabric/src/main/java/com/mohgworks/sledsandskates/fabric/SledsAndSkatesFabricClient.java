package com.mohgworks.sledsandskates.fabric;

import com.mohgworks.sledsandskates.client.ModClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.Registry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;

public class SledsAndSkatesFabricClient implements ClientModInitializer {
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public void onInitializeClient() {
        ModClient.registerEntityRenderers((id, provider) -> Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, id, provider));
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            RenderLayer layer = ModClient.bladeLayerFor(renderer);
            if (layer != null) helper.register(layer);
        });
    }
}
