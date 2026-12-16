package com.ddd.modernharderbedcrafting;

import com.ddd.modernharderbedcrafting.registry.ModBlocks;
import com.ddd.modernharderbedcrafting.registry.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(ModernHarderBedCrafting.MODID)
public final class ModernHarderBedCrafting {
    public static final String MODID = "modernharderbedcrafting";

    public ModernHarderBedCrafting(IEventBus modEventBus) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        modEventBus.addListener(this::addCreativeTabItems);
    }

    private void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModItems.BED_FRAME);
            event.accept(ModItems.BED_MATTRESS);
            event.accept(ModItems.BED_PILLOW);
            ModItems.BED_BLANKETS.values().forEach(event::accept);
        }
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.BED_FRAME_BASE);
            event.accept(ModItems.BED_FRAME_LEG);
            event.accept(ModItems.PADDED_WOOL);
            event.accept(ModItems.BED_FABRIC);
            event.accept(ModItems.BED_SPRING);
            event.accept(ModItems.ZOMBIE_CLOTH);
            event.accept(ModItems.WET_TATTERED_CLOTH);
            event.accept(ModItems.TATTERED_CLOTH);
        }
    }
}
