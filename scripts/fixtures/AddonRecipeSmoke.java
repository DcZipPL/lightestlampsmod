package dev.prefex.lightestlamp.gametest;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod("lightestlamp_smoke")
public final class AddonRecipeSmoke {
    private int tick;
    private static void require(boolean passed, String message) {
        if (!passed) throw new IllegalStateException(message);
    }

    public AddonRecipeSmoke() { NeoForge.EVENT_BUS.addListener(this::tick); }

    private void tick(ServerTickEvent.Post event) {
        if (++tick != 20) return;
        String addon=System.getProperty("fixture.addon");
        require(ModList.get().isLoaded(addon), "Integration mod missing");
        var server=event.getServer();
        var ops=RegistryOps.create(JsonOps.INSTANCE,server.registryAccess());
        var recipes=server.getRecipeManager().getRecipes();
        String type=addon.equals("enderio")?"enderio:sag_milling":"oritech:pulverizer";
        for (String material : new String[]{"ingot","raw"}) {
            int amount=material.equals("raw")?2:1;
            String name=(material.equals("raw")?"raw_lanthanum":"lanthanum_ingot")+(addon.equals("enderio")?"_sag_milling":"_grinding");
            String id="lightestlamp:compat/"+addon+"/"+name;
            var holder=recipes.stream().filter(h->h.id().identifier().toString().equals(id)).findFirst().orElseThrow(()->new IllegalStateException("Missing recipe "+id));
            var recipe=holder.value();
            require(BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType()).toString().equals(type),"Wrong type: "+id);
            JsonObject data=Recipe.CODEC.encodeStart(ops,recipe).getOrThrow().getAsJsonObject();
            String tag="#c:"+(material.equals("raw")?"raw_materials":"ingots")+"/lanthanum";
            JsonObject output;
            if (addon.equals("enderio")) {
                require(data.get("input").getAsString().equals(tag),"Wrong Ender IO input "+data);
                require(data.get("energy").getAsInt()==2400,"Wrong energy "+data);
                require(data.getAsJsonArray("outputs").size()==1,"Wrong output list "+data);
                output=data.getAsJsonArray("outputs").get(0).getAsJsonObject().getAsJsonObject("item");
            } else {
                require(data.getAsJsonArray("itemInputs").size()==1 && data.getAsJsonArray("itemInputs").get(0).getAsString().equals(tag),"Wrong Oritech input "+data);
                require(data.get("time").getAsInt()==40,"Wrong time "+data);
                require(data.getAsJsonArray("itemResults").size()==1,"Wrong output list "+data);
                output=data.getAsJsonArray("itemResults").get(0).getAsJsonObject();
            }
            require(output.get("id").getAsString().equals("lightestlamp:lanthanum_dust") && (output.has("count")?output.get("count").getAsInt():1)==amount,"Wrong output "+data);
            System.out.println("ADDON_RECIPE_RESULT: "+id+" type="+type+" input="+tag+" dust="+amount);
        }
        System.out.println("ADDON_RECIPE_COMPLETE: "+addon+" recipes=2");
        server.halt(false);
    }
}
