package com.ddd.modernharderbedcrafting.compat.jei;

import com.ddd.modernharderbedcrafting.ModernHarderBedCrafting;
import com.ddd.modernharderbedcrafting.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class InWorldTransformationCategory implements IRecipeCategory<InWorldTransformation> {
    public static final RecipeType<InWorldTransformation> RECIPE_TYPE = RecipeType.create(
            ModernHarderBedCrafting.MODID,
            "in_world_transformation",
            InWorldTransformation.class);

    private static final int WIDTH = 150;
    private static final int HEIGHT = 62;

    private final IDrawable icon;
    private final IDrawable arrow;

    public InWorldTransformationCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.WET_TATTERED_CLOTH.get()));
        this.arrow = guiHelper.getRecipeArrow();
    }

    @Override
    public RecipeType<InWorldTransformation> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.modernharderbedcrafting.in_world_transformation");
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, InWorldTransformation recipe, IFocusGroup focuses) {
        for (int index = 0; index < recipe.inputs().size(); index++) {
            builder.addInputSlot(4 + index * 22, 2)
                    .setStandardSlotBackground()
                    .addItemStacks(recipe.inputs().get(index));
        }

        if (!recipe.catalysts().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.CATALYST, 52, 2)
                    .setStandardSlotBackground()
                    .addItemStacks(recipe.catalysts());
        }

        builder.addOutputSlot(116, 2)
                .setOutputSlotBackground()
                .addItemStack(recipe.output());

        // Also index the result as a usage so U opens this in-world interaction page.
        builder.addInvisibleIngredients(RecipeIngredientRole.INPUT)
                .addItemStack(recipe.output());
    }

    @Override
    public void draw(
            InWorldTransformation recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY) {
        arrow.draw(guiGraphics, 82, 3);
        guiGraphics.drawWordWrap(
                Minecraft.getInstance().font,
                recipe.description(),
                4,
                26,
                WIDTH - 8,
                0xFF808080);
    }
}
