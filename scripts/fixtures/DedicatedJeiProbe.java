package dev.prefex.lightestlamp.gametest;

import dev.prefex.lightestlamp.plugins.JEIPlugin;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.common.Mod;

@Mod("lightestlamp_jei_probe")
@JeiPlugin
public final class DedicatedJeiProbe implements IModPlugin {
    @Override public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath("lightestlamp_jei_probe","sync");
    }

    @Override public void onRuntimeAvailable(IJeiRuntime runtime) {
        var recipes=runtime.getRecipeManager().createRecipeLookup(JEIPlugin.JEI_RECIPE).get().toList();
        var recipe=recipes.stream()
                .filter(r -> r.id().toString().equals("lightestlamp:extracted/basic_filter"))
                .findFirst().orElseThrow(() -> new IllegalStateException("Basic centrifuge recipe absent from actual JEI runtime"));
        var first=recipe.recipe().output().getFirst();
        if (recipes.size()!=6 || first.isEmpty()) throw new IllegalStateException("Incomplete JEI lookup: "+recipes.size());
        System.out.println("DEDICATED_JEI_RUNTIME: recipes="+recipes.size()+" basicOutput="
                +BuiltInRegistries.ITEM.getKey(first.getItem())+" count="+first.getCount());
    }
}
