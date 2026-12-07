package dev.prefex.lightestlamp.plugins;

import dev.prefex.lightestlamp.Util;
import dev.prefex.lightestlamp.init.ModBlocks;
import dev.prefex.lightestlamp.init.ModMiscs;
import dev.prefex.lightestlamp.machine.gascentrifuge.GasCentrifugeRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

@JeiPlugin
public class JEIPlugin implements IModPlugin
{
    public static final String GAS_CENTRIFUGE = "glowstone_centrifuge";

    public static final RecipeType<GasCentrifugeJeiRecipe> JEI_RECIPE = RecipeType.create(
            ModMiscs.GLOWSTONE_CENTRIFUGE_RECIPE_TYPE.getId().getNamespace(),
            ModMiscs.GLOWSTONE_CENTRIFUGE_RECIPE_TYPE.getId().getPath(),
            GasCentrifugeJeiRecipe.class
    );

    @Override
    public void registerRecipes(IRecipeRegistration reg)
    {
        List<GasCentrifugeJeiRecipe> recipes = Minecraft.getInstance().level.getRecipeManager()
                .getAllRecipesFor(ModMiscs.GLOWSTONE_CENTRIFUGE_RECIPE_TYPE.get())
                .stream()
                .map(GasCentrifugeJeiRecipe::fromHolder)
                .toList();

        reg.addRecipes(
                JEI_RECIPE, recipes
        );
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration reg) {
        reg.addRecipeCatalyst(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.GLOWSTONE_CENTRIFUGE.get()), JEI_RECIPE);
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration reg) {
        reg.addRecipeCategories(new GasCentrifugeRecipeCategory(reg.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(Util.MOD_ID, GAS_CENTRIFUGE);
    }

    public record GasCentrifugeJeiRecipe(ResourceLocation id, GasCentrifugeRecipe recipe) {
        static GasCentrifugeJeiRecipe fromHolder(RecipeHolder<GasCentrifugeRecipe> holder) {
            return new GasCentrifugeJeiRecipe(holder.id(), holder.value());
        }
    }
}
