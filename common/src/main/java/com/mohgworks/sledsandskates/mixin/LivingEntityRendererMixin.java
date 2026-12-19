package com.mohgworks.sledsandskates.mixin;

import com.mohgworks.sledsandskates.client.SkateBladeLayer;
import com.mohgworks.sledsandskates.skating.Skating;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The skate jump spin, and the small lift that puts skaters on their blades. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @ModifyVariable(method = "setupRotations", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float sledsandskates$spin(float bodyRot, LivingEntity entity, PoseStack poseStack, float bob, float bodyRotArg, float partialTicks) {
        return bodyRot + Skating.spinDegrees(entity, partialTicks);
    }

    @Inject(method = "setupRotations", at = @At("HEAD"))
    private void sledsandskates$standOnBlades(LivingEntity entity, PoseStack poseStack, float bob, float bodyRot, float partialTicks, float scale, CallbackInfo ci) {
        if (SkateBladeLayer.wearsSkates(entity) && !entity.isPassenger()) {
            poseStack.translate(0.0F, SkateBladeLayer.LIFT, 0.0F);
        }
    }
}
