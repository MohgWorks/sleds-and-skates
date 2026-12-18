package com.mohgworks.sledsandskates.skating;

import com.mohgworks.sledsandskates.SledsAndSkates;
import com.mohgworks.sledsandskates.advancement.ModAdvancements;
import com.mohgworks.sledsandskates.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Ice skate movement. On ice the blades lower the block friction and the air drag that slow you down,
 * so you build speed slowly (top speed about 9 blocks/s when sprinting) and coast a long way.
 * Off ice the blades cost 30% speed unless you sneak ("walk on the toe picks").
 */
public final class Skating {
    /** Horizontal blocks per tick that count as "full speed" (5 blocks/s): brittle ice holds, spins work. */
    public static final double FAST = 0.25;
    /** Hard cap on skating speed, blocks per tick (10 blocks/s), so sprint-jumping can't run away. */
    private static final double MAX_SPEED = 0.5;
    private static final int BLOCKS_PER_DURABILITY = 25;
    private static final int SPIN_COOLDOWN = 20;
    public static final int SPIN_TICKS = 10;
    private static final int THIN_ICE_GOAL = 20;
    /** Airborne ticks that still count as skating (a hop on the ice keeps your glide). */
    private static final int AIR_GRACE = 20;

    private static final Identifier ICE_FRICTION = SledsAndSkates.id("skate_glide");
    private static final Identifier ICE_DRAG = SledsAndSkates.id("skate_coast");
    private static final Identifier OFF_ICE = SledsAndSkates.id("skate_blades_off_ice");

    private Skating() {}

    public static SkateState state(LivingEntity entity) {
        return ((Skater) entity).sledsandskates$skateState();
    }

    public static boolean wearsSkates(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.FEET).is(ModItems.ICE_SKATES);
    }

    /** True while the entity skates over ice at full speed: brittle ice doesn't crack under it. */
    public static boolean isGliding(LivingEntity entity) {
        SkateState s = state(entity);
        return s.wearing && s.onIce && s.speed >= FAST;
    }

    /** Called at the start of every LivingEntity tick, on both sides. */
    public static void tick(LivingEntity entity) {
        SkateState s = state(entity);
        Level level = entity.level();
        double dy = s.hasLast ? entity.getY() - s.lastY : 0;
        s.speed = s.trackSpeed(entity.getX(), entity.getZ());
        s.lastY = entity.getY();
        s.hasLast = true;

        boolean wearing = wearsSkates(entity) && !entity.isPassenger() && !entity.isFallFlying()
                && !entity.isInWater() && !entity.isSpectator();
        if (!wearing) {
            if (s.wearing) {
                clearModifiers(entity);
                s.wearing = false;
                s.onIce = false;
                s.resetGlide();
            }
            s.wasOnGround = entity.onGround();
            return;
        }
        s.wearing = true;

        BlockPos below = entity.getBlockPosBelowThatAffectsMyMovement();
        BlockState belowState = level.getBlockState(below);
        if (entity.onGround()) {
            s.onIce = belowState.is(BlockTags.ICE);
            s.airTicks = 0;
        } else if (++s.airTicks > AIR_GRACE) {
            s.onIce = false;
        }

        if (s.onIce) {
            set(entity, Attributes.FRICTION_MODIFIER, ICE_FRICTION, -0.5);
            set(entity, Attributes.AIR_DRAG_MODIFIER, ICE_DRAG, -0.4);
            remove(entity, Attributes.MOVEMENT_SPEED, OFF_ICE);
            Vec3 motion = entity.getDeltaMovement();
            double horizontal = motion.horizontalDistance();
            if (horizontal > MAX_SPEED) {
                double scale = MAX_SPEED / horizontal;
                entity.setDeltaMovement(motion.x * scale, motion.y, motion.z * scale);
            }
        } else {
            remove(entity, Attributes.FRICTION_MODIFIER, ICE_FRICTION);
            remove(entity, Attributes.AIR_DRAG_MODIFIER, ICE_DRAG);
            if (entity.onGround() && !entity.isShiftKeyDown()) {
                set(entity, Attributes.MOVEMENT_SPEED, OFF_ICE, -0.3);
            } else if (entity.onGround()) {
                remove(entity, Attributes.MOVEMENT_SPEED, OFF_ICE);
            }
        }

        boolean jumped = s.wasOnGround && !entity.onGround() && dy >= 0.0;
        if (jumped && s.onIce && s.speed >= FAST * 0.8 && entity.tickCount - s.lastSpinTick >= SPIN_COOLDOWN) {
            spin(entity, s);
        }

        if (!level.isClientSide()) {
            serverTick(entity, s, below, belowState);
        }
        s.wasOnGround = entity.onGround();
    }

    private static void spin(LivingEntity entity, SkateState s) {
        s.lastSpinTick = entity.tickCount;
        s.spinStartTick = entity.tickCount;
        Level level = entity.level();
        if (level.isClientSide()) {
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4;
                level.addParticle(ParticleTypes.SNOWFLAKE, entity.getX() + Math.cos(angle) * 0.4, entity.getY() + 0.1,
                        entity.getZ() + Math.sin(angle) * 0.4, Math.cos(angle) * 0.05, 0.02, Math.sin(angle) * 0.05);
            }
            return;
        }
        s.spinsThisGlide++;
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS, 0.4F, 1.6F + level.getRandom().nextFloat() * 0.2F);
        if (s.spinsThisGlide >= 3 && entity instanceof ServerPlayer player) {
            ModAdvancements.award(player, ModAdvancements.TRIPLE_SPIN);
        }
    }

    private static void serverTick(LivingEntity entity, SkateState s, BlockPos below, BlockState belowState) {
        boolean stopped = s.speed < 0.05;
        if (stopped || (entity.onGround() && !s.onIce)) {
            s.resetGlide();
        }
        if (s.onIce && entity.onGround() && !stopped) {
            s.wear += s.speed;
            if (s.wear >= BLOCKS_PER_DURABILITY) {
                s.wear -= BLOCKS_PER_DURABILITY;
                if (!(entity instanceof ServerPlayer player && player.hasInfiniteMaterials())) {
                    entity.getItemBySlot(EquipmentSlot.FEET).hurtAndBreak(1, entity, EquipmentSlot.FEET);
                }
            }
            // Little ice chips behind fast skaters.
            if (s.speed >= FAST && entity.tickCount % 3 == 0 && entity.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, entity.getX(), entity.getY() + 0.05, entity.getZ(),
                        1, 0.15, 0.0, 0.15, 0.01);
            }
        }
        if (entity.onGround() && belowState.is(Blocks.BRITTLE_ICE) && s.speed >= FAST) {
            long key = below.asLong();
            if (key != s.lastBrittlePos) {
                s.lastBrittlePos = key;
                if (++s.thinIceCount >= THIN_ICE_GOAL && entity instanceof ServerPlayer player) {
                    ModAdvancements.award(player, ModAdvancements.THIN_ICE);
                }
            }
        }
    }

    /** Brittle ice started cracking under this skater: the "Thin Ice" run is over. */
    public static void onCracked(LivingEntity entity) {
        state(entity).thinIceCount = 0;
    }

    /** Extra body yaw for the cosmetic jump spin, in degrees (client render). */
    public static float spinDegrees(LivingEntity entity, float partialTicks) {
        SkateState s = state(entity);
        float t = (entity.tickCount - s.spinStartTick + partialTicks) / SPIN_TICKS;
        if (t <= 0 || t >= 1) return 0;
        // Ease out: fast start, gentle landing.
        float eased = 1 - (1 - t) * (1 - t);
        return eased * 360.0F;
    }

    private static void set(LivingEntity entity, Holder<Attribute> attribute, Identifier id, double amount) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance != null && !instance.hasModifier(id)) {
            instance.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    private static void remove(LivingEntity entity, Holder<Attribute> attribute, Identifier id) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance != null && instance.hasModifier(id)) {
            instance.removeModifier(id);
        }
    }

    private static void clearModifiers(LivingEntity entity) {
        remove(entity, Attributes.FRICTION_MODIFIER, ICE_FRICTION);
        remove(entity, Attributes.AIR_DRAG_MODIFIER, ICE_DRAG);
        remove(entity, Attributes.MOVEMENT_SPEED, OFF_ICE);
    }
}
