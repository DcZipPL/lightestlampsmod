package dev.prefex.lightestlamp.datagen;

import com.google.gson.JsonObject;
import dev.prefex.lightestlamp.Util;
import dev.prefex.lightestlamp.blocks.LightestLampBlock;
import dev.prefex.lightestlamp.init.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Block;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Emits the mod's existing model/blockstate layouts directly as JSON.
 * Hand-authored files are excluded; in-world Luminant states deliberately
 * reference the corresponding ordinary lamp, not the inventory overlay.
 */
public final class ModBlocksStateProvider implements DataProvider {
    private final PackOutput.PathProvider states;
    private final PackOutput.PathProvider models;

    public ModBlocksStateProvider(PackOutput output) {
        states = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "blockstates");
        models = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "models");
    }

    static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Util.MOD_ID, path);
    }

    static JsonObject model(String parent, Map<String, String> textures) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", parent);
        if (!textures.isEmpty()) {
            JsonObject mapping = new JsonObject();
            textures.forEach(mapping::addProperty);
            model.add("textures", mapping);
        }
        return model;
    }

    private static JsonObject variant(String model, int x, int y) {
        JsonObject entry = new JsonObject();
        entry.addProperty("model", id("block/" + model).toString());
        if (x != 0) entry.addProperty("x", x);
        if (y != 0) entry.addProperty("y", y);
        return entry;
    }

    private void saveModel(CachedOutput cache, List<CompletableFuture<?>> writes, String path, JsonObject model) {
        writes.add(DataProvider.saveStable(cache, model, models.json(id("block/" + path))));
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> writes = new ArrayList<>();
        for (var holder : ModBlocks.BLOCKS.getEntries()) {
            Block block = holder.get();
            String path = BuiltInRegistries.BLOCK.getKey(block).getPath();
            JsonObject variants = new JsonObject();
            if (block instanceof LightestLampBlock lamp && lamp.isLuminant()) {
                String base = path.substring("luminant_".length());
                if (lamp.profile().alwaysActive()) {
                    variants.add("", variant(base, 0, 0));
                } else {
                    variants.add("powered=false", variant(base, 0, 0));
                    variants.add("powered=true", variant(base + "_off", 0, 0));
                }
            } else if (block instanceof RotatedPillarBlock) {
                Map<String, String> textures = Map.of("end", id("block/" + path + "_end").toString(),
                        "side", id("block/" + path + "_side").toString());
                saveModel(cache, writes, path, model("minecraft:block/cube_column", textures));
                saveModel(cache, writes, path + "_horizontal", model("minecraft:block/cube_column_horizontal", textures));
                variants.add("axis=x", variant(path + "_horizontal", 90, 90));
                variants.add("axis=y", variant(path, 0, 0));
                variants.add("axis=z", variant(path + "_horizontal", 90, 0));
            } else if (block == ModBlocks.CLEAR_LAMP.get() || block == ModBlocks.ALPHA_LAMP.get()
                    || block == ModBlocks.BETA_LAMP.get() || block == ModBlocks.GAMMA_LAMP.get()
                    || block == ModBlocks.DELTA_LAMP.get() || block == ModBlocks.EPSILON_LAMP.get()
                    || block == ModBlocks.CURTAIN_BLOCK.get() || block == ModBlocks.OCC.get()
                    || block == ModBlocks.JUNGLE_LANTERN.get() || block == ModBlocks.LIGHT_AIR.get()
                    || block == ModBlocks.WATERLOGGABLE_LIGHT_AIR.get()) {
                continue;
            } else if (block == ModBlocks.GLOWSTONE_CENTRIFUGE.get()) {
                String base = id("block/machine/" + path).toString();
                saveModel(cache, writes, path, model("minecraft:block/cube_bottom_top",
                        Map.of("side", base + "_side", "bottom", base + "_bottom", "top", base)));
                variants.add("", variant(path, 0, 0));
            } else {
                JsonObject model = model("minecraft:block/cube_all", Map.of("all", id("block/" + path).toString()));
                if (block == ModBlocks.GLOWING_GLASS_BLOCK.get()) {
                    model.addProperty("render_type", "minecraft:cutout");
                }
                saveModel(cache, writes, path, model);
                variants.add("", variant(path, 0, 0));
            }
            JsonObject root = new JsonObject();
            root.add("variants", variants);
            writes.add(DataProvider.saveStable(cache, root, states.json(id(path))));
        }
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() { return "Lightest Lamps block states and models"; }
}
