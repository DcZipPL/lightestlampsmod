package dev.prefex.lightestlamp.plugins;

import dev.prefex.lightestlamp.Util;
import dev.prefex.lightestlamp.init.ModBlocks;
import dev.prefex.lightestlamp.machine.gascentrifuge.GasCentrifugeRecipe;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import dev.prefex.lightestlamp.plugins.JEIPlugin.GasCentrifugeJeiRecipe;
import static dev.prefex.lightestlamp.plugins.JEIPlugin.JEI_RECIPE;

public record GasCentrifugeRecipeCategory(IGuiHelper guiHelper) implements IRecipeCategory<GasCentrifugeJeiRecipe> {

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("container.lightestlamp.glowstone_centrifuge");
    }

    @Override
    public int getWidth() {
        return 142;
    }

    @Override
    public int getHeight() {
        return 70;
    }

    // JEI 29 renders extras after slots; this texture is the slot background.
    @Override
    public void draw(GasCentrifugeJeiRecipe view, IRecipeSlotsView slots, GuiGraphicsExtractor graphics,
                     double mouseX, double mouseY) {
        graphics.blit(RenderPipelines.GUI_TEXTURED,
                Identifier.fromNamespaceAndPath(Util.MOD_ID, "textures/gui/container/gas_centrifuge.png"),
                0, 0, 8, 8, getWidth(), getHeight(), 256, 256);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, GasCentrifugeJeiRecipe view, IFocusGroup focuses) {
        GasCentrifugeRecipe recipe = view.recipe();
        builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 8, 27).addIngredients(recipe.filter());
        builder.addSlot(RecipeIngredientRole.INPUT, 33, 27).addIngredients(recipe.input());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 91, 11).addIngredient(VanillaTypes.ITEM_STACK,recipe.output().get(0));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 119, 11).addIngredient(VanillaTypes.ITEM_STACK,recipe.output().get(1));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 91, 44).addIngredient(VanillaTypes.ITEM_STACK,recipe.output().get(2));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 119, 44).addIngredient(VanillaTypes.ITEM_STACK,recipe.output().get(3));
    }

    @Override
    public @NotNull IDrawable getIcon() {
        return guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.GLOWSTONE_CENTRIFUGE.get()));
    }

    @Override
    public @NotNull Identifier getIdentifier(GasCentrifugeJeiRecipe view) {
        return view.id();
    }

    @Override
    public RecipeType<GasCentrifugeJeiRecipe> getRecipeType() {
        return JEI_RECIPE;
    }
}
