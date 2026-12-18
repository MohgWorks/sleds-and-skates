package com.mohgworks.sledsandskates.mixin;

import com.mohgworks.sledsandskates.skating.Skating;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.BrittleIceBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Skating over brittle ice at full speed spreads your weight on the blades: it doesn't crack. */
@Mixin(BrittleIceBlock.class)
public abstract class BrittleIceBlockMixin {
    @Inject(method = "shouldEntityIncreaseCracking", at = @At("HEAD"), cancellable = true)
    private void sledsandskates$glideOver(Entity entity, BlockPos pos, ServerLevel level, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof LivingEntity living && Skating.isGliding(living)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "shouldEntityIncreaseCracking", at = @At("RETURN"))
    private void sledsandskates$cracked(Entity entity, BlockPos pos, ServerLevel level, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && entity instanceof LivingEntity living) {
            Skating.onCracked(living);
        }
    }
}
