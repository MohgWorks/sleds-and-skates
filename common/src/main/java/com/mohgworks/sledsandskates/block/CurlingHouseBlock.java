package com.mohgworks.sledsandskates.block;

import com.mohgworks.sledsandskates.entity.CurlingStone;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The curling target. You place it on the ice as the button (center); its rings are drawn three blocks wide.
 * A comparator next to it reads how close the nearest resting stone is: 15 on the button, down to 1 at the edge.
 */
public class CurlingHouseBlock extends CarpetBlock {
    /** Outer ring radius, in blocks (the rings drawn on the model). */
    public static final double HOUSE_RADIUS = 1.5;
    public static final double BUTTON_RADIUS = 0.2;

    public CurlingHouseBlock(Properties properties) {
        super(properties);
    }

    @Override
    public com.mojang.serialization.MapCodec<? extends CarpetBlock> codec() {
        return simpleCodec(CurlingHouseBlock::new);
    }

    public static double distanceToButton(BlockPos house, Vec3 at) {
        double dx = at.x - (house.getX() + 0.5);
        double dz = at.z - (house.getZ() + 0.5);
        return Math.sqrt(dx * dx + dz * dz);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        AABB area = new AABB(pos).inflate(HOUSE_RADIUS, 0.5, HOUSE_RADIUS);
        List<CurlingStone> stones = level.getEntitiesOfClass(CurlingStone.class, area, stone -> !stone.isSliding());
        double best = Double.MAX_VALUE;
        for (CurlingStone stone : stones) {
            best = Math.min(best, distanceToButton(pos, stone.position()));
        }
        if (best > HOUSE_RADIUS) return 0;
        return Math.max(1, 15 - (int) Math.floor(best / HOUSE_RADIUS * 15));
    }
}
