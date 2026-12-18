package com.mohgworks.sledsandskates.client;

import com.mohgworks.sledsandskates.entity.CurlingStone;
import com.mohgworks.sledsandskates.entity.ModEntities;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.jspecify.annotations.Nullable;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;

/** Client registrations shared by both loaders. */
public final class ModClient {
    public interface Registrar<T> {
        void register(Identifier id, T value);
    }

    private ModClient() {}

    public static void registerEntityRenderers(Registrar<EntityRendererProvider<?>> registrar) {
        ModEntities.SLEDS.forEach((wood, type) -> {
            EntityRendererProvider<AbstractBoat> provider = context -> new SledRenderer(context, wood, false);
            registrar.register(BuiltInRegistries.ENTITY_TYPE.getKey(type), provider);
        });
        ModEntities.CHEST_SLEDS.forEach((wood, type) -> {
            EntityRendererProvider<AbstractBoat> provider = context -> new SledRenderer(context, wood, true);
            registrar.register(BuiltInRegistries.ENTITY_TYPE.getKey(type), provider);
        });
        EntityRendererProvider<CurlingStone> stone = CurlingStoneRenderer::new;
        registrar.register(BuiltInRegistries.ENTITY_TYPE.getKey(ModEntities.CURLING_STONE), stone);
    }

    /** The skate blade layer for any renderer with a humanoid model (players, mannequins, zombies, armor stands...). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static @Nullable RenderLayer<?, ?> bladeLayerFor(LivingEntityRenderer<?, ?, ?> renderer) {
        if (renderer.getModel() instanceof HumanoidModel<?>) {
            return new SkateBladeLayer(renderer);
        }
        return null;
    }
}
