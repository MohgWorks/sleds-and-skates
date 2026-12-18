package com.mohgworks.sledsandskates.entity;

import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractChestBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** A sled with a chest strapped on the back: one rider and 27 slots. */
public class ChestSled extends AbstractChestBoat {
    private final SledPhysics.Run run = new SledPhysics.Run();

    public ChestSled(EntityType<? extends ChestSled> type, Level level, Supplier<Item> dropItem) {
        super(type, level, dropItem);
    }

    @Override
    protected double rideHeight(EntityDimensions dimensions) {
        return SledShape.RIDE_HEIGHT;
    }

    @Override
    public float getGroundFriction() {
        return SledPhysics.friction(this, super.getGroundFriction());
    }

    @Override
    public void tick() {
        super.tick();
        SledPhysics.tick(this, run);
    }

    @Override
    public float maxUpStep() {
        return SledShape.STEP;
    }

    @Override
    protected @Nullable SoundEvent getPaddleSound() {
        return null;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return SledPhysics.canCarry(this, passenger, getMaxPassengers());
    }
}
