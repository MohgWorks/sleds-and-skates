package com.mohgworks.sledsandskates.entity;

/** Size numbers shared by the entity and its model. */
public final class SledShape {
    public static final float WIDTH = 1.375F;
    public static final float HEIGHT = 0.4375F;
    /** Where the rider sits, above the entity's feet. */
    public static final double RIDE_HEIGHT = 0.25;
    /** Lets the sled slide up onto snow layers (not full blocks). */
    public static final float STEP = 0.5F;

    private SledShape() {}
}
