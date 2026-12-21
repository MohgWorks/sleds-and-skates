package com.mohgworks.sledsandskates.client;

import com.mohgworks.sledsandskates.entity.ModEntities;
import com.mohgworks.sledsandskates.item.CurlingStoneItem;
import com.mohgworks.sledsandskates.item.ModItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Client registrations: renderers, the curling stone tint and the skate blade layer. */
public final class ModClient {
    private ModClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(ModClient::registerRenderers);
        modBus.addListener(ModClient::addLayers);
        modBus.addListener((RegisterColorHandlersEvent.Item event) -> event.register(ModClient::curlingStoneColor, ModItems.CURLING_STONE));
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ModEntities.SLEDS.forEach((wood, type) -> event.registerEntityRenderer(type, context -> new SledRenderer(context, wood, false)));
        ModEntities.CHEST_SLEDS.forEach((wood, type) -> event.registerEntityRenderer(type, context -> new SledRenderer(context, wood, true)));
        event.registerEntityRenderer(ModEntities.CURLING_STONE, CurlingStoneRenderer::new);
    }

    /** Tint for the curling stone's handle (tint index 0): its dye color, red by default. */
    public static int curlingStoneColor(ItemStack stack, int tintIndex) {
        return tintIndex == 0 && stack.getItem() instanceof CurlingStoneItem item ? item.getColor(stack) : -1;
    }

    private static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            addBlades(rendererFor(event, type));
        }
        for (String skin : event.getSkins()) {
            addBlades(event.getSkin(skin));
        }
    }

    /** Forge 1.20.1 has no list of renderer types: ask for every type and skip the non-living ones. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static EntityRenderer<?> rendererFor(EntityRenderersEvent.AddLayers event, EntityType<?> type) {
        try {
            return (EntityRenderer<?>) event.getRenderer((EntityType) type);
        } catch (ClassCastException e) {
            return null;
        }
    }

    /** The skate blade layer for any renderer with a humanoid model (players, zombies, armor stands...). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void addBlades(EntityRenderer<?> renderer) {
        if (renderer instanceof LivingEntityRenderer living && living.getModel() instanceof HumanoidModel<?>) {
            living.addLayer(new SkateBladeLayer(living));
        }
    }
}
