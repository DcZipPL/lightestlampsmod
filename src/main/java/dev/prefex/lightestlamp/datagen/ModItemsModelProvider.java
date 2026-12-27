package dev.prefex.lightestlamp.datagen;

import com.google.gson.JsonObject;
import dev.prefex.lightestlamp.init.ModBlocks;
import dev.prefex.lightestlamp.init.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static dev.prefex.lightestlamp.datagen.ModBlocksStateProvider.id;
import static dev.prefex.lightestlamp.datagen.ModBlocksStateProvider.model;

/** Emit both the models and explicit 26.1 client-item references. */
public final class ModItemsModelProvider implements DataProvider {
    private final PackOutput.PathProvider models;
    private final PackOutput.PathProvider items;

    public ModItemsModelProvider(PackOutput output) {
        models = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "models");
        items = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "items");
    }

    static JsonObject clientItem(String path) {
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:model");
        entry.addProperty("model", id("item/" + path).toString());
        JsonObject root = new JsonObject();
        root.add("model", entry);
        return root;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> writes = new ArrayList<>();
        for (var holder : ModItems.ITEMS.getEntries()) {
            var item = holder.get();
            String path = BuiltInRegistries.ITEM.getKey(item).getPath();
            JsonObject itemModel;
            if (item instanceof BlockItem blockItem) {
                var block = blockItem.getBlock();
                // These have their own hand-authored client models.
                if (block == ModBlocks.OCC.get() || block == ModBlocks.LIGHT_AIR.get()
                        || block == ModBlocks.WATERLOGGABLE_LIGHT_AIR.get() || block == ModBlocks.JUNGLE_LANTERN.get()
                        || block == ModBlocks.CURTAIN_BLOCK.get()) {
                    continue;
                }
                if (path.startsWith("luminant_")) {
                    String base = path.substring("luminant_".length());
                    itemModel = model(id("item/luminant_lamp_template").toString(), Map.of(
                            "base", id("block/" + base).toString(),
                            "overlay", id("block/luminant_overlay").toString()));
                } else {
                    itemModel = model(id("block/" + path).toString(), Map.of());
                }
            } else {
                itemModel = model("minecraft:item/generated", Map.of("layer0", id("item/" + path).toString()));
            }
            writes.add(DataProvider.saveStable(cache, itemModel, models.json(id("item/" + path))));
            writes.add(DataProvider.saveStable(cache, clientItem(path), items.json(id(path))));
        }
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() { return "Lightest Lamps item models and client items"; }
}
