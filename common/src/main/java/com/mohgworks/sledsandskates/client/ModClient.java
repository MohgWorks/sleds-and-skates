package com.mohgworks.sledsandskates.client;

import com.mohgworks.sledsandskates.entity.CurlingStone;
import com.mohgworks.sledsandskates.entity.ModEntities;
import com.mohgworks.sledsandskates.item.ModItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import org.jetbrains.annotations.Nullable;

/** Client registrations shared by both loaders. */
public final class ModClient {
    public interface Registrar {
        <T extends net.minecraft.world.entity.Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider);
    }

    private ModClient() {}

    public static void registerEntityRenderers(Registrar registrar) {
        ModEntities.SLEDS.forEach((wood, type) -> registrar.<Boat>register(type, context -> new SledRenderer(context, wood, false)));
        ModEntities.CHEST_SLEDS.forEach((wood, type) -> registrar.<Boat>register(type, context -> new SledRenderer(context, wood, true)));
        registrar.<CurlingStone>register(ModEntities.CURLING_STONE, CurlingStoneRenderer::new);
    }

    /** Tint for the curling stone's handle (tint index 0): its dye color, red by default. */
    public static int curlingStoneColor(ItemStack stack, int tintIndex) {
        return tintIndex == 0 ? 0xFF000000 | DyedItemColor.getOrDefault(stack, ModItems.RED_HANDLE) : -1;
    }

    /** The skate blade layer for any renderer with a humanoid model (players, zombies, armor stands...). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static @Nullable RenderLayer<?, ?> bladeLayerFor(LivingEntityRenderer<?, ?> renderer) {
        if (renderer.getModel() instanceof HumanoidModel<?>) {
            return new SkateBladeLayer(renderer);
        }
        return null;
    }
}
