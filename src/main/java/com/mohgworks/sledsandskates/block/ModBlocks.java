package com.mohgworks.sledsandskates.block;

import com.mohgworks.sledsandskates.SledsAndSkates;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.RegisterEvent;

public final class ModBlocks {
    public static Block CURLING_HOUSE;

    private ModBlocks() {}

    public static void register(RegisterEvent.RegisterHelper<Block> helper) {
        CURLING_HOUSE = new CurlingHouseBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOL).strength(0.1F).sound(SoundType.WOOL).ignitedByLava().noOcclusion());
        helper.register(SledsAndSkates.id("curling_house"), CURLING_HOUSE);
    }
}
