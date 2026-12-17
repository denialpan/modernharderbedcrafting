package com.ddd.modernharderbedcrafting.compat.jei;

import com.ddd.modernharderbedcrafting.ModernHarderBedCrafting;
import com.ddd.modernharderbedcrafting.event.ClothInteractions;
import com.ddd.modernharderbedcrafting.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.neoforged.fml.ModList;

import java.util.List;

@JeiPlugin
public final class ModernHarderBedCraftingJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_ID = ResourceLocation.fromNamespaceAndPath(
            ModernHarderBedCrafting.MODID, "jei_plugin");
    private static final RecipeType<RecipeHolder<SmokingRecipe>> CREATE_FAN_SMOKING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath("create", "fan_smoking"));
    private static final RecipeType<RecipeHolder<AbstractCookingRecipe>> CREATE_FAN_BLASTING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath("create", "fan_blasting"));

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
                .filter(block -> ClothInteractions.isDryingSurface(block.defaultBlockState()))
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

        if (ModList.get().isLoaded("create")) {
            registerCreateFanDryingRecipes(registration);
        }
    }

    private static void registerCreateFanDryingRecipes(IRecipeRegistration registration) {
        Ingredient wetCloth = Ingredient.of(ModItems.WET_TATTERED_CLOTH.get());
        ItemStack dryCloth = new ItemStack(ModItems.TATTERED_CLOTH.get());

        SmokingRecipe smoking = new SmokingRecipe(
                "",
                CookingBookCategory.MISC,
                wetCloth,
                dryCloth,
                0.0F,
                100);
        BlastingRecipe blasting = new BlastingRecipe(
                "",
                CookingBookCategory.MISC,
                wetCloth,
                dryCloth,
                0.0F,
                50);

        registration.addRecipes(
                CREATE_FAN_SMOKING,
                List.of(new RecipeHolder<>(
                        ResourceLocation.fromNamespaceAndPath(ModernHarderBedCrafting.MODID, "bulk_smoking_tattered_cloth"),
                        smoking)));
        registration.addRecipes(
                CREATE_FAN_BLASTING,
                List.of(new RecipeHolder<AbstractCookingRecipe>(
                        ResourceLocation.fromNamespaceAndPath(ModernHarderBedCrafting.MODID, "bulk_blasting_tattered_cloth"),
                        blasting)));
    }
}
