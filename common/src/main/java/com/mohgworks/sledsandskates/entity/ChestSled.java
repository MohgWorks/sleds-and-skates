package com.mohgworks.sledsandskates.entity;

import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** A sled with a chest strapped on the back: one rider and 27 slots. */
public class ChestSled extends ChestBoat {
    private final SledPhysics.Run run = new SledPhysics.Run();
    private final Supplier<Item> dropItem;

    public ChestSled(EntityType<? extends ChestSled> type, Level level, String wood, Supplier<Item> dropItem) {
        super(type, level);
        this.dropItem = dropItem;
        // Only used for the planks a sled breaks into after a long fall; crimson and warped fall back to oak.
        setVariant(Boat.Type.byName(wood));
    }

    @Override
    public Item getDropItem() {
        return dropItem.get();
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(getDropItem());
    }

    @Override
    protected Component getTypeName() {
        return Component.translatable(getDropItem().getDescriptionId());
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        return SledPhysics.seat(this, passenger, super.getPassengerAttachmentPoint(passenger, dimensions, scale));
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
