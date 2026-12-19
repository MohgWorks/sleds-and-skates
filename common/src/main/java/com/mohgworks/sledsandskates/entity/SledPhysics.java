package com.mohgworks.sledsandskates.entity;

import com.mohgworks.sledsandskates.SledsAndSkates;
import com.mohgworks.sledsandskates.advancement.ModAdvancements;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Shared sled movement, used by both the plain and the chest sled. Sleds reuse the vanilla boat code
 * (riding, steering, breaking, leashing) and only change how the ground slows them down:
 * <ul>
 *   <li>ice: slick, capped at 16 blocks/s (boats on blue ice stay faster on purpose)</li>
 *   <li>snow and powder snow: a slow push on the flat (~3 blocks/s) that speeds up downhill, up to 12 blocks/s</li>
 *   <li>anything else: the sled drags along at about 1 block/s, so it is no land boat</li>
 * </ul>
 */
public final class SledPhysics {
    public static final TagKey<Block> SLED_SNOW = TagKey.create(Registries.BLOCK, SledsAndSkates.id("sled_snow"));

    static final float ICE_FRICTION = 0.98F;
    static final float SNOW_FRICTION = 0.82F;
    static final float DRAG_FRICTION = 0.55F;
    /** Hanging over the edge of a step: keep sliding. */
    static final float EDGE_FRICTION = 0.98F;
    /** Snow while heading down a slope: the sled keeps its speed between the steps. */
    static final float DOWNHILL_FRICTION = 0.96F;
    private static final double ICE_MAX = 0.8;
    private static final double SNOW_MAX = 0.6;
    private static final double DOWNHILL_PUSH = 0.02;
    private static final double AIR_KEEP = 1.08;
    private static final double DOWNHILL_GOAL = 100;
    private static final double DOWNHILL_DROP = 15;

    /** NONE: nothing under the sled's middle or corners, e.g. tipping over the edge of a step. */
    public enum Ground { ICE, SNOW, OTHER, NONE }

    /** Per-sled bookkeeping for the "Downhill From Here" advancement and the downhill push. */
    public static final class Run {
        double lastY = Double.NaN;
        double lastX = Double.NaN;
        double lastZ;
        double distance;
        double startY;
        int slowTicks;
    }

    private SledPhysics() {}

    /**
     * What the sled is sliding on. Looks under the middle first, then under the corners, so a sled
     * hanging half over the edge of a snow step still counts as on snow.
     */
    public static Ground ground(Boat sled) {
        AABB box = sled.getBoundingBox();
        double y = box.minY - 0.001;
        Ground found = ground(sled, sled.getX(), y, sled.getZ());
        if (found != null) return found;
        double[][] corners = {{box.minX, box.minZ}, {box.minX, box.maxZ}, {box.maxX, box.minZ}, {box.maxX, box.maxZ}};
        for (double[] corner : corners) {
            found = ground(sled, corner[0], y, corner[1]);
            if (found != null) return found;
        }
        return Ground.NONE;
    }

    private static @Nullable Ground ground(Boat sled, double x, double y, double z) {
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockState state = sled.level().getBlockState(pos);
        if (state.is(BlockTags.ICE)) return Ground.ICE;
        if (state.is(SLED_SNOW)) return Ground.SNOW;
        return state.getCollisionShape(sled.level(), pos).isEmpty() ? null : Ground.OTHER;
    }

    /** Replaces the boat's land friction; keeps 0 (in the air) as it is. */
    public static float friction(Boat sled, float vanilla) {
        if (vanilla <= 0.0F) return vanilla;
        return switch (ground(sled)) {
            case ICE -> ICE_FRICTION;
            case SNOW -> sled.isVehicle() && downhill(sled) ? DOWNHILL_FRICTION : SNOW_FRICTION;
            case OTHER -> DRAG_FRICTION;
            case NONE -> EDGE_FRICTION;
        };
    }

    /**
     * True when the ground drops away within a few blocks ahead. Minecraft hills are stairs of whole
     * blocks, so "downhill" means the next step down is close, not that the block under us is tilted.
     */
    public static boolean downhill(Boat sled) {
        Vec3 motion = sled.getDeltaMovement();
        Vec3 dir = motion.horizontalDistanceSqr() > 1.0E-4
                ? new Vec3(motion.x, 0, motion.z).normalize()
                : Vec3.directionFromRotation(0, sled.getYRot());
        int floorY = Mth.floor(sled.getBoundingBox().minY - 0.01);
        for (int step = 1; step <= 3; step++) {
            BlockPos ahead = BlockPos.containing(sled.getX() + dir.x * step, floorY, sled.getZ() + dir.z * step);
            BlockState state = sled.level().getBlockState(ahead);
            if (!state.is(SLED_SNOW) && state.getCollisionShape(sled.level(), ahead).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** Runs after the boat tick (which already moved the sled). */
    public static void tick(Boat sled, Run run) {
        double y = sled.getY();
        double dropped = Double.isNaN(run.lastY) ? 0 : run.lastY - y;
        run.lastY = y;
        Vec3 motion = sled.getDeltaMovement();
        double speed = motion.horizontalDistance();
        Ground ground = ground(sled);

        if (sled.isControlledByLocalInstance() && sled.isVehicle()) {
            if (!sled.onGround() && !sled.isInWater() && dropped > 0.0 && sled.getGroundFriction() <= 0.0F) {
                // The boat code brakes hard in the air (x0.9 a tick). A sled hopping down a step
                // should keep its speed, so give most of it back.
                motion = new Vec3(motion.x * AIR_KEEP, motion.y, motion.z * AIR_KEEP);
            }
            boolean snowy = ground == Ground.SNOW || ground == Ground.NONE;
            if (speed > 0.02 && (dropped > 0.01 || (snowy && downhill(sled)))) {
                // Going downhill: gravity pulls the sled along the way it is already sliding.
                motion = motion.add(motion.x / speed * DOWNHILL_PUSH, 0, motion.z / speed * DOWNHILL_PUSH);
                speed = motion.horizontalDistance();
            }
            double max = ground == Ground.ICE ? ICE_MAX : SNOW_MAX;
            if (speed > max) {
                motion = new Vec3(motion.x * max / speed, motion.y, motion.z * max / speed);
            }
            sled.setDeltaMovement(motion);
        }

        if (!sled.level().isClientSide) {
            // Not xo/zo: a rider's moves reach the server between ticks, after xo was set.
            double moved = Double.isNaN(run.lastX) ? 0 : Math.hypot(sled.getX() - run.lastX, sled.getZ() - run.lastZ);
            run.lastX = sled.getX();
            run.lastZ = sled.getZ();
            trackRun(sled, run, moved > 4 ? 0 : moved);
        }
    }

    private static void trackRun(Boat sled, Run run, double moved) {
        if (moved < 0.05 || !sled.isVehicle()) {
            if (++run.slowTicks > 20) {
                run.distance = 0;
                run.startY = sled.getY();
            }
            return;
        }
        if (run.distance == 0) run.startY = sled.getY();
        run.slowTicks = 0;
        run.distance += moved;
        if (run.distance >= DOWNHILL_GOAL && run.startY - sled.getY() >= DOWNHILL_DROP) {
            for (Entity passenger : sled.getPassengers()) {
                if (passenger instanceof ServerPlayer player) {
                    ModAdvancements.award(player, ModAdvancements.DOWNHILL);
                }
            }
        }
    }

    /** Seats riders on the low sled deck instead of the boat's higher seat. */
    public static Vec3 seat(Boat sled, Entity passenger, Vec3 vanilla) {
        return new Vec3(vanilla.x, SledShape.RIDE_HEIGHT, vanilla.z);
    }

    /** One rider plus one small passenger (a pet or a baby villager), never two grown-ups. */
    public static boolean canCarry(Boat sled, Entity passenger, int max) {
        if (sled.getPassengers().size() >= max) return false;
        if (sled.getPassengers().isEmpty()) return true;
        return passenger.getBbWidth() <= 0.6F && passenger.getBbHeight() <= 1.0F;
    }
}
