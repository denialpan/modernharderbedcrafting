package com.ddd.modernharderbedcrafting.registry;

import com.ddd.modernharderbedcrafting.ModernHarderBedCrafting;
import com.ddd.modernharderbedcrafting.item.BedBlanketItem;
import com.ddd.modernharderbedcrafting.item.WetTatteredClothItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(ModernHarderBedCrafting.MODID);

    public static final DeferredItem<BlockItem> BED_FRAME = ITEMS.registerSimpleBlockItem(
            "bed_frame", ModBlocks.BED_FRAME, new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> BED_MATTRESS = ITEMS.registerSimpleItem(
            "bed_mattress", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> BED_PILLOW = ITEMS.registerSimpleItem(
            "bed_pillow", new Item.Properties().stacksTo(1));

    public static final DeferredItem<Item> BED_FRAME_BASE = ITEMS.registerSimpleItem("bed_frame_base");
    public static final DeferredItem<Item> BED_FRAME_LEG = ITEMS.registerSimpleItem("bed_frame_leg");
    public static final DeferredItem<Item> PADDED_WOOL = ITEMS.registerSimpleItem("padded_wool");
    public static final DeferredItem<Item> BED_FABRIC = ITEMS.registerSimpleItem("bed_fabric");
    public static final DeferredItem<Item> BED_SPRING = ITEMS.registerSimpleItem("bed_spring");
    public static final DeferredItem<Item> ZOMBIE_CLOTH = ITEMS.registerSimpleItem("zombie_cloth");
    public static final DeferredItem<WetTatteredClothItem> WET_TATTERED_CLOTH = ITEMS.registerItem(
            "wet_tattered_cloth", WetTatteredClothItem::new);
    public static final DeferredItem<Item> TATTERED_CLOTH = ITEMS.registerSimpleItem("tattered_cloth");

    public static final Map<DyeColor, DeferredItem<BedBlanketItem>> BED_BLANKETS = new EnumMap<>(DyeColor.class);

    static {
        for (DyeColor color : DyeColor.values()) {
            String name = "bed_blanket_" + color.getName();
            BED_BLANKETS.put(color, ITEMS.registerItem(name,
                    properties -> new BedBlanketItem(color, properties.stacksTo(1))));
        }
    }

    private ModItems() {
    }
}
