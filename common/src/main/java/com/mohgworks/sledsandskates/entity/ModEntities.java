package com.mohgworks.sledsandskates.entity;

import com.mohgworks.sledsandskates.SledsAndSkates;
import com.mohgworks.sledsandskates.item.ModItems;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
    /** One sled per wood type, in the order the creative tab shows them. */
    public static final List<String> WOODS = List.of("oak", "spruce", "birch", "jungle", "acacia", "dark_oak",
            "mangrove", "cherry", "pale_oak", "poplar", "bamboo", "crimson", "warped");

    public static final Map<String, EntityType<Sled>> SLEDS = new LinkedHashMap<>();
    public static final Map<String, EntityType<ChestSled>> CHEST_SLEDS = new LinkedHashMap<>();
    public static EntityType<CurlingStone> CURLING_STONE;

    private ModEntities() {}

    public static void register() {
        for (String wood : WOODS) {
            SLEDS.put(wood, register(wood + "_sled", EntityType.Builder
                    .<Sled>of((type, level) -> new Sled(type, level, () -> ModItems.SLEDS.get(wood)), MobCategory.MISC)
                    .noLootTable().sized(SledShape.WIDTH, SledShape.HEIGHT).eyeHeight(SledShape.HEIGHT).clientTrackingRange(10)));
            CHEST_SLEDS.put(wood, register(wood + "_chest_sled", EntityType.Builder
                    .<ChestSled>of((type, level) -> new ChestSled(type, level, () -> ModItems.CHEST_SLEDS.get(wood)), MobCategory.MISC)
                    .noLootTable().sized(SledShape.WIDTH, SledShape.HEIGHT).eyeHeight(SledShape.HEIGHT).clientTrackingRange(10)));
        }
        CURLING_STONE = register("curling_stone", EntityType.Builder.<CurlingStone>of(CurlingStone::new, MobCategory.MISC)
                .noLootTable().sized(0.6F, 0.375F).clientTrackingRange(8).updateInterval(1));
    }

    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, SledsAndSkates.id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }
}
