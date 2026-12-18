package com.mohgworks.sledsandskates.mixin;

import com.mohgworks.sledsandskates.client.SkateBladeLayer;
import com.mohgworks.sledsandskates.skating.Skating;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The skate jump spin, and the small lift that puts skaters on their blades. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void sledsandskates$spin(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
        float spin = Skating.spinDegrees(entity, partialTicks);
        if (spin != 0) {
            state.bodyRot += spin;
        }
    }

    @Inject(method = "setupRotations", at = @At("HEAD"))
    private void sledsandskates$standOnBlades(LivingEntityRenderState state, PoseStack poseStack, float bodyRot, float entityScale, CallbackInfo ci) {
        if (state instanceof HumanoidRenderState humanoid && SkateBladeLayer.wearsSkates(humanoid) && !humanoid.isPassenger) {
            poseStack.translate(0.0F, SkateBladeLayer.LIFT, 0.0F);
        }
    }
}
