package com.mohgworks.sledsandskates.client;

import com.mohgworks.sledsandskates.SledsAndSkates;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;

/** The boat renderer's pose and hurt wobble, with the sled model and no water patch. */
public class SledRenderer extends EntityRenderer<Boat> {
    private final ResourceLocation texture;
    private final SledModel model;

    public SledRenderer(EntityRendererProvider.Context context, String wood, boolean chest) {
        super(context);
        this.texture = SledsAndSkates.id("textures/entity/" + (chest ? "chest_sled/" : "sled/") + wood + ".png");
        this.model = new SledModel(SledModel.create(chest).bakeRoot());
        this.shadowRadius = 0.6F;
    }

    @Override
    public void render(Boat sled, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.375F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        float hurt = sled.getHurtTime() - partialTicks;
        float damage = Math.max(0.0F, sled.getDamage() - partialTicks);
        if (hurt > 0.0F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(hurt) * hurt * damage / 10.0F * sled.getHurtDir()));
        }
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        model.renderToBuffer(poseStack, buffers.getBuffer(model.renderType(texture)), light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
        super.render(sled, yaw, partialTicks, poseStack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Boat sled) {
        return texture;
    }
}
