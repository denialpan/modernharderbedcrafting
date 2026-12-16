package com.ddd.modernharderbedcrafting.registry;

import com.ddd.modernharderbedcrafting.ModernHarderBedCrafting;
import com.ddd.modernharderbedcrafting.block.AssemblyBedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(ModernHarderBedCrafting.MODID);

    public static final DeferredBlock<AssemblyBedBlock> BED_FRAME = BLOCKS.registerBlock(
            "bed_frame",
            properties -> new AssemblyBedBlock(AssemblyBedBlock.Stage.FRAME, properties),
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.2F).sound(SoundType.WOOD).noOcclusion());

    public static final DeferredBlock<AssemblyBedBlock> BED_FRAME_MATTRESS = BLOCKS.registerBlock(
            "bed_frame_mattress",
            properties -> new AssemblyBedBlock(AssemblyBedBlock.Stage.MATTRESS, properties),
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.2F).sound(SoundType.WOOL).noOcclusion());

    public static final DeferredBlock<AssemblyBedBlock> BED_FRAME_MATTRESS_PILLOW = BLOCKS.registerBlock(
            "bed_frame_mattress_pillow",
            properties -> new AssemblyBedBlock(AssemblyBedBlock.Stage.PILLOW, properties),
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.2F).sound(SoundType.WOOL).noOcclusion());

    private ModBlocks() {
    }
}
