package com.mohgworks.sledsandskates.mixin;

import com.mohgworks.sledsandskates.skating.SkateState;
import com.mohgworks.sledsandskates.skating.Skater;
import com.mohgworks.sledsandskates.skating.Skating;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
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

    /** Forge asks the block state for its friction: the ice under a skater grips less. */
    @Redirect(method = "travel", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/level/block/state/BlockState;getFriction(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)F"))
    private float sledsandskates$bladeFriction(BlockState state, LevelReader level, BlockPos pos, Entity entity) {
        return Skating.blockFriction((LivingEntity) (Object) this, state.getFriction(level, pos, entity));
    }

    /** The 0.91 air drag in the normal (not swimming, not gliding) branch of travel. */
    @ModifyConstant(method = "travel", constant = @Constant(floatValue = 0.91F))
    private float sledsandskates$coast(float drag) {
        return Skating.airDrag((LivingEntity) (Object) this, drag);
    }
}
