package com.ddd.modernharderbedcrafting.compat.jei;

import com.ddd.modernharderbedcrafting.ModernHarderBedCrafting;
import com.ddd.modernharderbedcrafting.event.ClothInteractions;
import com.ddd.modernharderbedcrafting.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

@JeiPlugin
public final class ModernHarderBedCraftingJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_ID = ResourceLocation.fromNamespaceAndPath(
            ModernHarderBedCrafting.MODID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new InWorldTransformationCategory(
                registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<ItemStack> strippedLogs = BuiltInRegistries.BLOCK.stream()
                .filter(block -> ClothInteractions.isStrippedLog(block.defaultBlockState()))
                .map(block -> new ItemStack(block.asItem()))
                .filter(stack -> !stack.isEmpty())
                .toList();

        InWorldTransformation waterMixing = new InWorldTransformation(
                List.of(
                        List.of(new ItemStack(ModItems.ZOMBIE_CLOTH.get())),
                        List.of(new ItemStack(Items.CHARCOAL))),
                List.of(new ItemStack(Items.WATER_BUCKET)),
                new ItemStack(ModItems.WET_TATTERED_CLOTH.get()),
                Component.translatable("jei.modernharderbedcrafting.wet_tattered_cloth.description"));
        InWorldTransformation drying = new InWorldTransformation(
                List.of(
                        List.of(new ItemStack(ModItems.WET_TATTERED_CLOTH.get())),
                        strippedLogs),
                List.of(),
                new ItemStack(ModItems.TATTERED_CLOTH.get()),
                Component.translatable("jei.modernharderbedcrafting.tattered_cloth.description"));

        registration.addRecipes(InWorldTransformationCategory.RECIPE_TYPE, List.of(waterMixing, drying));
    }
}
