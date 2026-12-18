package com.mohgworks.sledsandskates.item;

import com.mohgworks.sledsandskates.SledsAndSkates;
import com.mohgworks.sledsandskates.block.ModBlocks;
import com.mohgworks.sledsandskates.entity.ModEntities;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

public final class ModItems {
    public static final List<Item> ALL = new ArrayList<>();

    public static final TagKey<Item> REPAIRS_ICE_SKATES = TagKey.create(Registries.ITEM, SledsAndSkates.id("repairs_ice_skates"));
    public static final ResourceKey<EquipmentAsset> ICE_SKATES_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, SledsAndSkates.id("ice_skates"));

    /** Armor 1, 195 durability (15 x 13 for boots), enchantable like leather. */
    public static final ArmorMaterial ICE_SKATES_MATERIAL = new ArmorMaterial(15, defense(), 15,
            SoundEvents.ARMOR_EQUIP_IRON, 0.0F, 0.0F, REPAIRS_ICE_SKATES, ICE_SKATES_ASSET);

    /** Default handle color: curling red. Dye a stone to make the other team's set. */
    public static final int RED_HANDLE = 0xC0392B;

    public static Item ICE_SKATES;
    public static Item CURLING_STONE;
    public static Item BROOM;
    public static Item CURLING_HOUSE;
    public static final Map<String, Item> SLEDS = new LinkedHashMap<>();
    public static final Map<String, Item> CHEST_SLEDS = new LinkedHashMap<>();

    private ModItems() {}

    public static void register() {
        ICE_SKATES = register("ice_skates", Item::new, new Item.Properties().humanoidArmor(ICE_SKATES_MATERIAL, ArmorType.BOOTS));
        CURLING_STONE = register("curling_stone", CurlingStoneItem::new, new Item.Properties().stacksTo(8)
                .component(DataComponents.DYED_COLOR, new DyedItemColor(RED_HANDLE)));
        BROOM = register("broom", BroomItem::new, new Item.Properties().durability(64));
        CURLING_HOUSE = register("curling_house", properties -> new BlockItem(ModBlocks.CURLING_HOUSE, properties),
                new Item.Properties().useBlockDescriptionPrefix());
        for (String wood : ModEntities.WOODS) {
            SLEDS.put(wood, register(wood + "_sled", BoatItem::new,
                    new Item.Properties().stacksTo(1).spawns(ModEntities.SLEDS.get(wood))));
        }
        for (String wood : ModEntities.WOODS) {
            CHEST_SLEDS.put(wood, register(wood + "_chest_sled", BoatItem::new,
                    new Item.Properties().stacksTo(1).spawns(ModEntities.CHEST_SLEDS.get(wood))));
        }
    }

    private static Map<ArmorType, Integer> defense() {
        Map<ArmorType, Integer> map = new EnumMap<>(ArmorType.class);
        map.put(ArmorType.BOOTS, 1);
        map.put(ArmorType.LEGGINGS, 0);
        map.put(ArmorType.CHESTPLATE, 0);
        map.put(ArmorType.HELMET, 0);
        map.put(ArmorType.BODY, 0);
        return map;
    }

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, SledsAndSkates.id(name));
        Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
        ALL.add(item);
        return item;
    }
}
