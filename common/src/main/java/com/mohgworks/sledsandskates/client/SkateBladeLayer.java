package com.mohgworks.sledsandskates.client;

import com.mohgworks.sledsandskates.SledsAndSkates;
import com.mohgworks.sledsandskates.item.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;

/** Draws a steel blade under each boot of anything wearing Ice Skates. */
public class SkateBladeLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
    private static final Identifier TEXTURE = SledsAndSkates.id("textures/entity/skate_blade.png");
    /** The skater's model is drawn this much higher (in blocks) so the blades stand on the ice. */
    public static final float LIFT = 2.0F / 16.0F;
    private static Model.Simple blade;

    public SkateBladeLayer(RenderLayerParent<S, M> renderer) {
        super(renderer);
    }

    public static boolean wearsSkates(HumanoidRenderState state) {
        return state.feetEquipment.is(ModItems.ICE_SKATES);
    }

    private static Model.Simple blade() {
        if (blade == null) {
            MeshDefinition mesh = new MeshDefinition();
            mesh.getRoot().addOrReplaceChild("blade", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-0.5F, 13.0F, -4.5F, 1.0F, 1.0F, 9.0F)
                    .texOffs(0, 12).addBox(-0.5F, 12.0F, -5.5F, 1.0F, 1.0F, 1.0F)
                    .texOffs(4, 12).addBox(-0.5F, 12.0F, -2.5F, 1.0F, 1.0F, 1.0F)
                    .texOffs(8, 12).addBox(-0.5F, 12.0F, 1.5F, 1.0F, 1.0F, 1.0F), PartPose.ZERO);
            ModelPart root = LayerDefinition.create(mesh, 32, 16).bakeRoot();
            blade = new Model.Simple(root, RenderTypes::entityCutout);
        }
        return blade;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, S state, float yRot, float xRot) {
        if (state.isInvisible || !wearsSkates(state)) return;
        M model = getParentModel();
        for (ModelPart leg : new ModelPart[] {model.leftLeg, model.rightLeg}) {
            poseStack.pushPose();
            model.root().translateAndRotate(poseStack);
            leg.translateAndRotate(poseStack);
            collector.submitModel(blade(), Unit.INSTANCE, poseStack, TEXTURE, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            poseStack.popPose();
        }
    }
}
