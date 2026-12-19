package com.mohgworks.sledsandskates.item;

import com.mohgworks.sledsandskates.entity.CurlingStone;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Hold use to sweep the ice in front of a sliding curling stone: it slows down less and goes further. */
public class BroomItem extends Item {
    private static final double REACH = 4.5;

    public BroomItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BRUSH;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        int ticks = getUseDuration(stack, user) - ticksRemaining;
        if (ticks % 5 == 0) {
            serverLevel.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BRUSH_GENERIC, SoundSource.PLAYERS, 0.5F, 1.2F);
        }
        List<CurlingStone> stones = serverLevel.getEntitiesOfClass(CurlingStone.class, user.getBoundingBox().inflate(REACH, 1, REACH),
                CurlingStone::isSliding);
        boolean swept = false;
        for (CurlingStone stone : stones) {
            stone.sweep();
            swept = true;
            Vec3 ahead = stone.position().add(stone.getDeltaMovement().normalize().scale(0.6));
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, ahead.x, ahead.y + 0.05, ahead.z, 2, 0.2, 0.0, 0.2, 0.02);
        }
        if (swept && ticks % 20 == 0) {
            stack.hurtAndBreak(1, user, user.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
    }
}
