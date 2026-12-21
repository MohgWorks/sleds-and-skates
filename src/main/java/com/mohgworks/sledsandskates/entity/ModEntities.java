package com.mohgworks.sledsandskates.entity;

import com.mohgworks.sledsandskates.SledsAndSkates;
import com.mohgworks.sledsandskates.item.ModItems;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.RegisterEvent;

public final class ModEntities {
    /** One sled per wood type, in the order the creative tab shows them. */
    public static final List<String> WOODS = List.of("oak", "spruce", "birch", "jungle", "acacia", "dark_oak",
            "mangrove", "cherry", "bamboo", "crimson", "warped");

    public static final Map<String, EntityType<Sled>> SLEDS = new LinkedHashMap<>();
    public static final Map<String, EntityType<ChestSled>> CHEST_SLEDS = new LinkedHashMap<>();
    public static EntityType<CurlingStone> CURLING_STONE;

    private ModEntities() {}

    public static void register(RegisterEvent.RegisterHelper<EntityType<?>> helper) {
        for (String wood : WOODS) {
            SLEDS.put(wood, register(helper, wood + "_sled", EntityType.Builder
                    .<Sled>of((type, level) -> new Sled(type, level, wood, () -> ModItems.SLEDS.get(wood)), MobCategory.MISC)
                    .sized(SledShape.WIDTH, SledShape.HEIGHT).clientTrackingRange(10)));
            CHEST_SLEDS.put(wood, register(helper, wood + "_chest_sled", EntityType.Builder
                    .<ChestSled>of((type, level) -> new ChestSled(type, level, wood, () -> ModItems.CHEST_SLEDS.get(wood)), MobCategory.MISC)
                    .sized(SledShape.WIDTH, SledShape.HEIGHT).clientTrackingRange(10)));
        }
        CURLING_STONE = register(helper, "curling_stone", EntityType.Builder.<CurlingStone>of(CurlingStone::new, MobCategory.MISC)
                .sized(0.6F, 0.375F).clientTrackingRange(8).updateInterval(1));
    }

    private static <T extends Entity> EntityType<T> register(RegisterEvent.RegisterHelper<EntityType<?>> helper, String name,
                                                             EntityType.Builder<T> builder) {
        EntityType<T> type = builder.build(SledsAndSkates.id(name).toString());
        helper.register(SledsAndSkates.id(name), type);
        return type;
    }
}
