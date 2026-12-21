package com.mohgworks.sledsandskates.client;

import com.mohgworks.sledsandskates.entity.CurlingStone;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;

/** Draws the stone with its own item model (granite body, dyed handle), turning slowly while it slides. */
public class CurlingStoneRenderer extends EntityRenderer<CurlingStone> {
    private final ItemRenderer itemRenderer;

    public CurlingStoneRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
        this.shadowRadius = 0.3F;
    }

    @Override
    public void render(CurlingStone stone, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.5F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - stone.getViewYRot(partialTicks)));
        itemRenderer.renderStatic(stone.getItem(), ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, poseStack, buffers,
                stone.level(), stone.getId());
        poseStack.popPose();
        super.render(stone, yaw, partialTicks, poseStack, buffers, light);
    }

    @Override
    @SuppressWarnings("deprecation")
    public ResourceLocation getTextureLocation(CurlingStone stone) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
