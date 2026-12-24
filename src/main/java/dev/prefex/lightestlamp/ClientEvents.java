package dev.prefex.lightestlamp;

import dev.prefex.lightestlamp.init.ModMiscs;
import dev.prefex.lightestlamp.machine.gascentrifuge.GasCentrifugeScreen;
import dev.prefex.lightestlamp.machine.gascentrifuge.GasCentrifugeRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import java.util.List;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = Util.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {
    }

    private static volatile List<RecipeHolder<GasCentrifugeRecipe>> centrifugeRecipes = List.of();

    public static List<RecipeHolder<GasCentrifugeRecipe>> centrifugeRecipes() {
        return centrifugeRecipes;
    }

    // JEI's startup observer runs at LOWEST; publish the server's new list first.
    @SubscribeEvent
    static void recipesReceived(RecipesReceivedEvent event) {
        centrifugeRecipes = List.copyOf(event.getRecipeMap().byType(ModMiscs.GLOWSTONE_CENTRIFUGE_RECIPE_TYPE.get()));
    }

    @SubscribeEvent
    static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        centrifugeRecipes = List.of();
    }

    @SubscribeEvent
    static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMiscs.GAS_CENTRIFUGE.get(), GasCentrifugeScreen::new);
    }
}
