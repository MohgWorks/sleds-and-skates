package com.mohgworks.sledsandskates.item;

import com.mohgworks.sledsandskates.SledsAndSkates;
import com.mohgworks.sledsandskates.block.ModBlocks;
import com.mohgworks.sledsandskates.entity.ModEntities;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.RegisterEvent;

public final class ModItems {
    public static final List<Item> ALL = new ArrayList<>();

    public static final TagKey<Item> REPAIRS_ICE_SKATES = TagKey.create(Registries.ITEM, SledsAndSkates.id("repairs_ice_skates"));

    /** Default handle color: curling red. Dye a stone to make the other team's set. */
    public static final int RED_HANDLE = 0xC0392B;

    /** Armor 1 on the feet, enchantable like leather; worn texture textures/models/armor/ice_skates_layer_1.png. */
    public static final ArmorMaterial ICE_SKATES_MATERIAL = new ArmorMaterial() {
        @Override public int getDurabilityForType(ArmorItem.Type type) { return 13 * 15; }
        @Override public int getDefenseForType(ArmorItem.Type type) { return type == ArmorItem.Type.BOOTS ? 1 : 0; }
        @Override public int getEnchantmentValue() { return 15; }
        @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_IRON; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(REPAIRS_ICE_SKATES); }
        @Override public String getName() { return SledsAndSkates.MOD_ID + ":ice_skates"; }
        @Override public float getToughness() { return 0.0F; }
        @Override public float getKnockbackResistance() { return 0.0F; }
    };

    public static Item ICE_SKATES;
    public static Item CURLING_STONE;
    public static Item BROOM;
    public static Item CURLING_HOUSE;
    public static final Map<String, Item> SLEDS = new LinkedHashMap<>();
    public static final Map<String, Item> CHEST_SLEDS = new LinkedHashMap<>();

    private ModItems() {}

    public static void register(RegisterEvent.RegisterHelper<Item> helper) {
        ICE_SKATES = register(helper, "ice_skates", new ArmorItem(ICE_SKATES_MATERIAL, ArmorItem.Type.BOOTS, new Item.Properties()));
        CURLING_STONE = register(helper, "curling_stone", new CurlingStoneItem(new Item.Properties().stacksTo(8)));
        BROOM = register(helper, "broom", new BroomItem(new Item.Properties().durability(64)));
        CURLING_HOUSE = register(helper, "curling_house", new BlockItem(ModBlocks.CURLING_HOUSE, new Item.Properties()));
        for (String wood : ModEntities.WOODS) {
            SLEDS.put(wood, register(helper, wood + "_sled",
                    new SledItem(() -> ModEntities.SLEDS.get(wood), new Item.Properties().stacksTo(1))));
        }
        for (String wood : ModEntities.WOODS) {
            CHEST_SLEDS.put(wood, register(helper, wood + "_chest_sled",
                    new SledItem(() -> ModEntities.CHEST_SLEDS.get(wood), new Item.Properties().stacksTo(1))));
        }
    }

    private static Item register(RegisterEvent.RegisterHelper<Item> helper, String name, Item item) {
        helper.register(SledsAndSkates.id(name), item);
        ALL.add(item);
        return item;
    }
}
