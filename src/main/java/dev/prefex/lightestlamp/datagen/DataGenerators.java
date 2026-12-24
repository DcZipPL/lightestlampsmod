package dev.prefex.lightestlamp.datagen;

import dev.prefex.lightestlamp.Util;
import dev.prefex.lightestlamp.datagen.tags.ModTagsProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import java.util.Collections;
import java.util.List;

@EventBusSubscriber(modid = Util.MOD_ID)
public class DataGenerators {
    @SubscribeEvent
    public static void gatherClient(GatherDataEvent.Client event) {
        gatherCommon(event);
        event.createProvider(ModBlocksStateProvider::new);
        event.createProvider(ModItemsModelProvider::new);
    }

    @SubscribeEvent
    public static void gatherServer(GatherDataEvent.Server event) {
        gatherCommon(event);
    }

    private static void gatherCommon(GatherDataEvent event) {
        event.createProvider(ModRecipeProvider.Runner::new);
        event.createProvider((output, lookup) -> new LootTableProvider(
                output, Collections.emptySet(),
                List.of(new LootTableProvider.SubProviderEntry(ModLootTables::new, LootContextParamSets.BLOCK)),
                lookup));
        event.createProvider((output, lookup) -> new ModTagsProvider.ModBlockTagsProvider(output, lookup, Util.MOD_ID));
    }
}
