package com.mohgworks.sledsandskates.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mohgworks.sledsandskates.skating.SkateState;
import com.mohgworks.sledsandskates.skating.Skater;
import com.mohgworks.sledsandskates.skating.Skating;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements Skater {
    @Unique
    private final SkateState sledsandskates$skateState = new SkateState();

    @Override
    public SkateState sledsandskates$skateState() {
        return sledsandskates$skateState;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void sledsandskates$skate(CallbackInfo ci) {
        Skating.tick((LivingEntity) (Object) this);
    }

    /** Vanilla and Fabric: the ice under a skater grips less. */
    @ModifyExpressionValue(method = "travel", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getFriction()F"))
    private float sledsandskates$bladeFriction(float friction) {
        return Skating.blockFriction((LivingEntity) (Object) this, friction);
    }

    /** NeoForge asks the block state for its friction instead. */
    @ModifyExpressionValue(method = "travel", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFriction(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)F"))
    private float sledsandskates$bladeFrictionNeoForge(float friction) {
        return Skating.blockFriction((LivingEntity) (Object) this, friction);
    }

    /** The 0.91 air drag in the normal (not swimming, not gliding) branch of travel. */
    @ModifyConstant(method = "travel", constant = @Constant(floatValue = 0.91F))
    private float sledsandskates$coast(float drag) {
        return Skating.airDrag((LivingEntity) (Object) this, drag);
    }
}
