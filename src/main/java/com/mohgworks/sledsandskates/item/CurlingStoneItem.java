package com.mohgworks.sledsandskates.item;

import com.mohgworks.sledsandskates.entity.CurlingStone;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.level.Level;

/**
 * Hold use to wind up, let go to slide the stone along the ice. A longer hold slides it further
 * (full power after one second). Sneak while letting go to curl it to the left instead of the right.
 */
public class CurlingStoneItem extends Item implements DyeableLeatherItem {
    private static final int FULL_POWER_TICKS = 20;
    private static final double MIN_SPEED = 0.2;
    private static final double MAX_SPEED = 0.85;

    public CurlingStoneItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    /** Undyed stones have the red handle. */
    @Override
    public int getColor(ItemStack stack) {
        CompoundTag display = stack.getTagElement(TAG_DISPLAY);
        return display != null && display.contains(TAG_COLOR, 99) ? display.getInt(TAG_COLOR) : ModItems.RED_HANDLE;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    public static float power(int ticksHeld) {
        return Mth.clamp(ticksHeld / (float) FULL_POWER_TICKS, 0.0F, 1.0F);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTime) {
        if (!(entity instanceof Player player)) return;
        int held = getUseDuration(stack) - remainingTime;
        if (held < 3) return;
        double speed = Mth.lerp((double) power(held), MIN_SPEED, MAX_SPEED);
        if (level instanceof ServerLevel serverLevel) {
            CurlingStone stone = CurlingStone.thrown(serverLevel, player, stack, speed);
            serverLevel.addFreshEntity(stone);
            serverLevel.playSound(null, stone.getX(), stone.getY(), stone.getZ(), ModSounds.stone(true), SoundSource.PLAYERS, 0.8F, 0.7F);
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
    }
}
