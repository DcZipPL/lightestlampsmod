package dev.prefex.lightestlamp.plugins;

import dev.prefex.lightestlamp.machine.gascentrifuge.GasCentrifugeRecipe;
import dev.prefex.lightestlamp.plugins.JEIPlugin.GasCentrifugeJeiRecipe;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class GasCentrifugeRecipeIdentityTest {
    @Test
    void exposesDistinctDataPackRecipeIdsToJei() {
        var category = new GasCentrifugeRecipeCategory(null);
        var basicId = Identifier.fromNamespaceAndPath("lightestlamp", "extracted/basic_filter");
        var neonId = Identifier.fromNamespaceAndPath("lightestlamp", "extracted/neon_filter");
        // Contents are irrelevant to bookmark identity and are never rendered by this test.
        var recipe = new GasCentrifugeRecipe(null, null, null, null, null, null);
        var basic = GasCentrifugeJeiRecipe.fromHolder(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, basicId), recipe));
        var neon = GasCentrifugeJeiRecipe.fromHolder(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, neonId), recipe));

        assertEquals(basicId, category.getRegistryName(basic));
        assertEquals(neonId, category.getRegistryName(neon));
        assertNotEquals(category.getRegistryName(basic), category.getRegistryName(neon));
    }
}
