package com.mohgworks.sledsandskates.skating;

/** Per-entity skating bookkeeping, kept on every LivingEntity through a mixin. */
public final class SkateState {
    public boolean wearing;
    public boolean onIce;
    public boolean wasOnGround = true;
    public int airTicks;
    public double lastY;
    public boolean hasLast;
    /** Horizontal blocks moved last tick. */
    public double speed;
    /** Blocks skated since the blades last lost durability. */
    public double wear;
    public int lastSpinTick = -100;
    public int spinsThisGlide;
    public int thinIceCount;
    public long lastBrittlePos = Long.MIN_VALUE;
    /** Client only: when the current spin started (entity tick count), for the render spin. */
    public int spinStartTick = -100;

    private static final int WINDOW = 8;
    private final double[] historyX = new double[WINDOW];
    private final double[] historyZ = new double[WINDOW];
    private int historyIndex;
    private int historySize;

    /**
     * Average horizontal speed over the last few ticks. A plain per-tick delta is useless on a server:
     * player moves arrive in uneven batches (two in one tick, none in the next).
     */
    public double trackSpeed(double x, double z) {
        int oldest = historySize < WINDOW ? 0 : historyIndex;
        double speed = 0;
        if (historySize > 0) {
            double dx = x - historyX[oldest];
            double dz = z - historyZ[oldest];
            speed = Math.sqrt(dx * dx + dz * dz) / historySize;
            if (speed > 3) { // teleported
                historySize = 0;
                speed = 0;
            }
        }
        historyX[historyIndex] = x;
        historyZ[historyIndex] = z;
        historyIndex = (historyIndex + 1) % WINDOW;
        historySize = Math.min(historySize + 1, WINDOW);
        return speed;
    }

    public void resetGlide() {
        spinsThisGlide = 0;
        thinIceCount = 0;
        lastBrittlePos = Long.MIN_VALUE;
    }
}
