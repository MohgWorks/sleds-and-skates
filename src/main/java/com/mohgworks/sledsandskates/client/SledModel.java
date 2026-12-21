package com.mohgworks.sledsandskates.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.vehicle.Boat;

/**
 * A plank deck on two steel runners that curl up at the front. Drawn with the boat renderer's
 * pose: X runs along the sled (front is +X), Y points down, y = 6 is the ground.
 */
public class SledModel extends EntityModel<Boat> {
    private final ModelPart root;

    public SledModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.root = root;
    }

    public static LayerDefinition create(boolean chest) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("deck", CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, 1.0F, -6.0F, 24.0F, 2.0F, 12.0F), PartPose.ZERO);
        root.addOrReplaceChild("back_rail", CubeListBuilder.create().texOffs(0, 26).addBox(-12.0F, -1.0F, -6.0F, 1.0F, 2.0F, 12.0F), PartPose.ZERO);
        for (int side = 0; side < 2; side++) {
            float z = side == 0 ? 4.0F : -5.0F;
            String name = side == 0 ? "left" : "right";
            root.addOrReplaceChild(name + "_runner", CubeListBuilder.create().texOffs(0, 16 + side * 3)
                    .addBox(-13.0F, 5.0F, z, 26.0F, 1.0F, 1.0F), PartPose.ZERO);
            root.addOrReplaceChild(name + "_curl", CubeListBuilder.create().texOffs(56, 16 + side * 7)
                    .addBox(13.0F, 0.0F, z, 1.0F, 6.0F, 1.0F)
                    .addBox(11.0F, -1.0F, z, 3.0F, 1.0F, 1.0F), PartPose.ZERO);
            root.addOrReplaceChild(name + "_struts", CubeListBuilder.create().texOffs(66, 16 + side * 4)
                    .addBox(-9.0F, 3.0F, z, 1.0F, 2.0F, 1.0F)
                    .addBox(0.0F, 3.0F, z, 1.0F, 2.0F, 1.0F)
                    .addBox(8.0F, 3.0F, z, 1.0F, 2.0F, 1.0F), PartPose.ZERO);
        }
        if (chest) {
            // Same layout as the vanilla chest boat, so the chest part of its texture fits as-is.
            root.addOrReplaceChild("chest_bottom", CubeListBuilder.create().texOffs(0, 76).addBox(0.0F, 0.0F, 0.0F, 12.0F, 8.0F, 12.0F),
                    PartPose.offsetAndRotation(0.0F, -7.0F, -6.0F, 0.0F, (float) (-Math.PI / 2), 0.0F));
            root.addOrReplaceChild("chest_lid", CubeListBuilder.create().texOffs(0, 59).addBox(0.0F, 0.0F, 0.0F, 12.0F, 4.0F, 12.0F),
                    PartPose.offsetAndRotation(0.0F, -11.0F, -6.0F, 0.0F, (float) (-Math.PI / 2), 0.0F));
            root.addOrReplaceChild("chest_lock", CubeListBuilder.create().texOffs(0, 59).addBox(0.0F, 0.0F, 0.0F, 2.0F, 4.0F, 1.0F),
                    PartPose.offsetAndRotation(1.0F, -8.0F, -1.0F, 0.0F, (float) (-Math.PI / 2), 0.0F));
        }
        return LayerDefinition.create(mesh, 128, chest ? 128 : 32);
    }

    @Override
    public void setupAnim(Boat entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        root.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
    }
}
