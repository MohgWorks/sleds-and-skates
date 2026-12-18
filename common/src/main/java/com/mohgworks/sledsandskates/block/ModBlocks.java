package com.mohgworks.sledsandskates.block;

import com.mohgworks.sledsandskates.SledsAndSkates;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {
    public static Block CURLING_HOUSE;

    private ModBlocks() {}

    public static void register() {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, SledsAndSkates.id("curling_house"));
        CURLING_HOUSE = Registry.register(BuiltInRegistries.BLOCK, key, new CurlingHouseBlock(BlockBehaviour.Properties.of()
                .setId(key).mapColor(MapColor.WOOL).strength(0.1F).sound(BlockSoundSets.WOOL).ignitedByLava().noOcclusion()));
    }
}
