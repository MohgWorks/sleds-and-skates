package com.mohgworks.sledsandskates.client;

import com.mohgworks.sledsandskates.SledsAndSkates;
import com.mohgworks.sledsandskates.item.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/** Draws a steel blade under each boot of anything wearing Ice Skates. */
public class SkateBladeLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation TEXTURE = SledsAndSkates.id("textures/entity/skate_blade.png");
    /** The skater's model is drawn this much higher (in blocks) so the blades stand on the ice. */
    public static final float LIFT = 2.0F / 16.0F;
    private static ModelPart blade;

    public SkateBladeLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    public static boolean wearsSkates(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.FEET).is(ModItems.ICE_SKATES);
    }

    private static ModelPart blade() {
        if (blade == null) {
            MeshDefinition mesh = new MeshDefinition();
            mesh.getRoot().addOrReplaceChild("blade", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-0.5F, 13.0F, -4.5F, 1.0F, 1.0F, 9.0F)
                    .texOffs(0, 12).addBox(-0.5F, 12.0F, -5.5F, 1.0F, 1.0F, 1.0F)
                    .texOffs(4, 12).addBox(-0.5F, 12.0F, -2.5F, 1.0F, 1.0F, 1.0F)
                    .texOffs(8, 12).addBox(-0.5F, 12.0F, 1.5F, 1.0F, 1.0F, 1.0F), PartPose.ZERO);
            blade = LayerDefinition.create(mesh, 32, 16).bakeRoot();
        }
        return blade;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, T entity, float limbSwing, float limbSwingAmount,
                       float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isInvisible() || !wearsSkates(entity)) return;
        M model = getParentModel();
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutout(TEXTURE));
        for (ModelPart leg : new ModelPart[] {model.leftLeg, model.rightLeg}) {
            poseStack.pushPose();
            leg.translateAndRotate(poseStack);
            blade().render(poseStack, buffer, light, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
        }
    }
}
