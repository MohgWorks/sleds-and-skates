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
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.Ingredient;

public final class ModItems {
    public static final List<Item> ALL = new ArrayList<>();

    public static final TagKey<Item> REPAIRS_ICE_SKATES = TagKey.create(Registries.ITEM, SledsAndSkates.id("repairs_ice_skates"));

    /** Default handle color: curling red. Dye a stone to make the other team's set. */
    public static final int RED_HANDLE = 0xC0392B;

    /** Armor 1, enchantable like leather; the worn texture is textures/models/armor/ice_skates_layer_1.png. */
    public static Holder<ArmorMaterial> ICE_SKATES_MATERIAL;
    public static Item ICE_SKATES;
    public static Item CURLING_STONE;
    public static Item BROOM;
    public static Item CURLING_HOUSE;
    public static final Map<String, Item> SLEDS = new LinkedHashMap<>();
    public static final Map<String, Item> CHEST_SLEDS = new LinkedHashMap<>();

    private ModItems() {}

    public static void register() {
        Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        for (ArmorItem.Type type : ArmorItem.Type.values()) defense.put(type, type == ArmorItem.Type.BOOTS ? 1 : 0);
        ICE_SKATES_MATERIAL = Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL, SledsAndSkates.id("ice_skates"),
                new ArmorMaterial(defense, 15, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(REPAIRS_ICE_SKATES),
                        List.of(new ArmorMaterial.Layer(SledsAndSkates.id("ice_skates"))), 0.0F, 0.0F));

        // 195 durability (15 x 13 for boots), like the 26.4 version.
        ICE_SKATES = register("ice_skates", p -> new ArmorItem(ICE_SKATES_MATERIAL, ArmorItem.Type.BOOTS, p),
                new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(15)));
        CURLING_STONE = register("curling_stone", CurlingStoneItem::new, new Item.Properties().stacksTo(8)
                .component(DataComponents.DYED_COLOR, new DyedItemColor(RED_HANDLE, true)));
        BROOM = register("broom", BroomItem::new, new Item.Properties().durability(64));
        CURLING_HOUSE = register("curling_house", properties -> new BlockItem(ModBlocks.CURLING_HOUSE, properties),
                new Item.Properties());
        for (String wood : ModEntities.WOODS) {
            SLEDS.put(wood, register(wood + "_sled", p -> new SledItem(ModEntities.SLEDS.get(wood), p),
                    new Item.Properties().stacksTo(1)));
        }
        for (String wood : ModEntities.WOODS) {
            CHEST_SLEDS.put(wood, register(wood + "_chest_sled", p -> new SledItem(ModEntities.CHEST_SLEDS.get(wood), p),
                    new Item.Properties().stacksTo(1)));
        }
    }

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        Item item = Registry.register(BuiltInRegistries.ITEM, SledsAndSkates.id(name), factory.apply(properties));
        ALL.add(item);
        return item;
    }
}
