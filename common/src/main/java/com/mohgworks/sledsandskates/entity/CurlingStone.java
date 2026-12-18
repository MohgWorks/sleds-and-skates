package com.mohgworks.sledsandskates.entity;

import com.mohgworks.sledsandskates.advancement.ModAdvancements;
import com.mohgworks.sledsandskates.block.CurlingHouseBlock;
import com.mohgworks.sledsandskates.block.ModBlocks;
import com.mohgworks.sledsandskates.item.ModItems;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A thrown curling stone. It slides along ice and slows down slowly, curls a little as it slows,
 * knocks other stones away, and goes further while someone sweeps in front of it with a Broom.
 * Off ice it stops within a block or two. Hit it or use it to pick it back up.
 */
public class CurlingStone extends Entity {
    private static final EntityDataAccessor<ItemStack> DATA_ITEM = SynchedEntityData.defineId(CurlingStone.class, EntityDataSerializers.ITEM_STACK);

    static final double RADIUS = 0.3;
    private static final double ICE_GLIDE = 0.985;
    private static final double SWEPT_GLIDE = 0.992;
    private static final double OFF_ICE_GLIDE = 0.55;
    /** Steady extra slowdown on ice, blocks/tick², so a stone always comes to rest. */
    private static final double ICE_DECEL = 0.0012;
    private static final double REST_SPEED = 0.004;
    private static final double CURL = 0.006;

    private int sweptTicks;
    private int curl = 1;
    private boolean moving;
    private @Nullable UUID thrower;

    public CurlingStone(EntityType<? extends CurlingStone> type, Level level) {
        super(type, level);
    }

    public static CurlingStone thrown(Level level, Player player, ItemStack stack, double speed) {
        CurlingStone stone = new CurlingStone(ModEntities.CURLING_STONE, level);
        Vec3 look = Vec3.directionFromRotation(0, player.getYRot());
        stone.setPos(player.getX() + look.x * 0.9, player.getY() + 0.05, player.getZ() + look.z * 0.9);
        stone.setYRot(player.getYRot());
        stone.setDeltaMovement(look.x * speed, 0, look.z * speed);
        stone.setItem(stack);
        stone.curl = player.isShiftKeyDown() ? -1 : 1;
        stone.moving = true;
        stone.thrower = player.getUUID();
        return stone;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_ITEM, ItemStack.EMPTY);
    }

    public ItemStack getItem() {
        ItemStack stack = entityData.get(DATA_ITEM);
        return stack.isEmpty() ? new ItemStack(ModItems.CURLING_STONE) : stack;
    }

    public void setItem(ItemStack stack) {
        entityData.set(DATA_ITEM, stack.copyWithCount(1));
    }

    public boolean isSliding() {
        return getDeltaMovement().horizontalDistanceSqr() > REST_SPEED * REST_SPEED;
    }

    /** A Broom swept the ice in front of this stone. */
    public void sweep() {
        sweptTicks = 4;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            return;
        }
        applyGravity();
        Vec3 motion = getDeltaMovement();
        double speed = motion.horizontalDistance();
        boolean onIce = onGround() && level().getBlockState(getBlockPosBelowThatAffectsMyMovement()).is(BlockTags.ICE);
        if (onGround() && speed > 0) {
            double glide = onIce ? (sweptTicks > 0 ? SWEPT_GLIDE : ICE_GLIDE) : OFF_ICE_GLIDE;
            double newSpeed = Math.max(0, speed * glide - (onIce && sweptTicks <= 0 ? ICE_DECEL : 0));
            if (onIce && newSpeed > 0) {
                // The stone curls more as it slows down, like the real thing.
                double angle = curl * CURL * (1.0 - Math.min(newSpeed / 0.5, 1.0));
                double cos = Math.cos(angle), sin = Math.sin(angle);
                double x = motion.x * cos - motion.z * sin;
                double z = motion.x * sin + motion.z * cos;
                motion = new Vec3(x, motion.y, z);
            }
            motion = new Vec3(motion.x / speed * newSpeed, motion.y, motion.z / speed * newSpeed);
        }
        if (sweptTicks > 0) sweptTicks--;

        Vec3 before = position();
        move(MoverType.SELF, motion);
        Vec3 moved = position().subtract(before);
        if (horizontalCollision) {
            boolean blockedX = Math.abs(moved.x) < Math.abs(motion.x) * 0.5;
            boolean blockedZ = Math.abs(moved.z) < Math.abs(motion.z) * 0.5;
            motion = new Vec3(blockedX ? -motion.x * 0.4 : motion.x, motion.y, blockedZ ? -motion.z * 0.4 : motion.z);
            if (motion.horizontalDistance() > 0.05) clack(0.6F);
        }
        if (onGround() && motion.y < 0) {
            motion = new Vec3(motion.x, 0, motion.z);
        }
        if (onGround() && motion.horizontalDistance() < REST_SPEED) {
            motion = new Vec3(0, motion.y, 0);
        }
        setDeltaMovement(motion);
        collideWithStones();

        boolean nowMoving = isSliding();
        if (moving && !nowMoving && onGround()) {
            cameToRest();
        }
        moving = nowMoving;
    }

    /** Equal-mass, nearly elastic hits between stones (the takeout shot). */
    private void collideWithStones() {
        List<CurlingStone> others = level().getEntitiesOfClass(CurlingStone.class, getBoundingBox().inflate(0.2), other -> other != this);
        for (CurlingStone other : others) {
            Vec3 between = new Vec3(other.getX() - getX(), 0, other.getZ() - getZ());
            double distance = between.length();
            if (distance >= RADIUS * 2 || distance < 1.0E-4) continue;
            Vec3 normal = between.scale(1.0 / distance);
            Vec3 mine = getDeltaMovement();
            Vec3 theirs = other.getDeltaMovement();
            double approach = mine.subtract(theirs).dot(normal);
            if (approach > 0) {
                Vec3 impulse = normal.scale(approach * 0.95);
                setDeltaMovement(mine.subtract(impulse));
                other.setDeltaMovement(theirs.add(impulse));
                other.moving = true;
                other.thrower = thrower;
                clack((float) Math.min(1.0, approach * 3));
            }
            // Push apart so they don't stick together.
            double overlap = RADIUS * 2 - distance;
            other.setPos(other.getX() + normal.x * overlap, other.getY(), other.getZ() + normal.z * overlap);
        }
    }

    private void clack(float volume) {
        level().playSound(null, getX(), getY(), getZ(), com.mohgworks.sledsandskates.item.ModSounds.stone(false), SoundSource.NEUTRAL, Math.max(0.3F, volume), 1.5F);
    }

    private void cameToRest() {
        if (!(level() instanceof ServerLevel serverLevel)) return;
        BlockPos center = blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, -1, -2), center.offset(2, 1, 2))) {
            if (!serverLevel.getBlockState(pos).is(ModBlocks.CURLING_HOUSE)) continue;
            serverLevel.updateNeighbourForOutputSignal(pos, ModBlocks.CURLING_HOUSE);
            double distance = CurlingHouseBlock.distanceToButton(pos, position());
            if (distance > CurlingHouseBlock.HOUSE_RADIUS) continue;
            Component message = Component.translatable("message.sledsandskates.stone_in_house",
                    String.format(java.util.Locale.ROOT, "%.2f", distance));
            for (ServerPlayer player : serverLevel.getPlayers(p -> p.distanceToSqr(this) < 48 * 48)) {
                player.sendOverlayMessage(message);
            }
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY() + 0.3, getZ(), 6, 0.2, 0.1, 0.2, 0.01);
            if (distance <= CurlingHouseBlock.BUTTON_RADIUS && thrower != null
                    && serverLevel.getPlayerByUUID(thrower) instanceof ServerPlayer player) {
                ModAdvancements.award(player, ModAdvancements.BUTTON);
            }
        }
    }

    /** Lets a stone slide up onto a carpet (the Curling House) instead of bouncing off it. */
    @Override
    public float maxUpStep() {
        return 0.1F;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) {
        return false;
    }

    @Override
    public void push(Entity entity) {
        // Walking into a stone nudges it along the ice.
        if (entity instanceof CurlingStone || entity.isPassengerOfSameVehicle(this)) return;
        super.push(entity);
        moving = true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (isRemoved()) return true;
        if (!(source.getEntity() instanceof Player player)) return false;
        if (!player.hasInfiniteMaterials()) {
            spawnAtLocation(level, getItem());
        }
        discard();
        return true;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (isSliding()) return InteractionResult.PASS;
        if (!level().isClientSide()) {
            ItemStack stack = getItem();
            if (!player.hasInfiniteMaterials() && !player.getInventory().add(stack) && level() instanceof ServerLevel serverLevel) {
                spawnAtLocation(serverLevel, stack);
            }
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.4F, 1.0F);
            discard();
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public @Nullable ItemStack getPickResult() {
        return getItem().copy();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.store("item", ItemStack.CODEC, getItem());
        output.putInt("curl", curl);
        output.storeNullable("thrower", UUIDUtil.CODEC, thrower);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        input.read("item", ItemStack.CODEC).ifPresent(this::setItem);
        curl = input.getIntOr("curl", 1) < 0 ? -1 : 1;
        thrower = input.read("thrower", UUIDUtil.CODEC).orElse(null);
    }
}
