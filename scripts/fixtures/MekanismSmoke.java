package dev.prefex.lightestlamp.gametest;

import mekanism.api.MekanismRegistries;
import mekanism.api.chemical.ChemicalStackTemplate;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.SingleInputRecipe;
import mekanism.api.recipes.TwoInputMekRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStackTemplate;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import java.util.Map;
import java.util.HashMap;
import java.util.List;

@Mod("lightestlamp_smoke")
public final class MekanismSmoke {
    public MekanismSmoke() { NeoForge.EVENT_BUS.addListener(this::tick); }
    private int tick;
    private static void require(boolean value,String msg) {
        if (!value) throw new IllegalStateException(msg);
    }
    private void tick(ServerTickEvent.Post event) {
        if (++tick!=20) return;
        require(ModList.get().isLoaded("mekanism"),"Mekanism not loaded");
        require(!ModList.get().isLoaded("kubejs"),"Fixture not isolated");
        for (String item : List.of("crystal_lanthanum","shard_lanthanum","clump_lanthanum","dirty_dust_lanthanum"))
            require(BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath("lightestlamp",item)),"Missing item "+item);
        var chemicals=event.getServer().registryAccess().lookupOrThrow(MekanismRegistries.Keys.CHEMICAL);
        for (String slurry : List.of("dirty_lanthanum","clean_lanthanum")) {
            var key=net.minecraft.resources.ResourceKey.create(MekanismRegistries.Keys.CHEMICAL,Identifier.fromNamespaceAndPath("lightestlamp",slurry));
            var chemical=chemicals.getOrThrow(key).value();
            require(chemical.tint()==0xff78dde3 && chemical.icon().getPath().endsWith(slurry.startsWith("dirty")?"/dirty":"/clean"),"Incorrect slurry "+slurry);
        }
        var context=net.minecraft.world.item.crafting.display.SlotDisplayContext.fromLevel(event.getServer().overworld());
        var expected=Map.ofEntries(
Map.entry("lanthanum_clump_from_ore","lightestlamp:clump_lanthanum@3"),
                Map.entry("lanthanum_clump_from_raw","lightestlamp:clump_lanthanum@2"),
                Map.entry("lanthanum_clump_from_shard","lightestlamp:clump_lanthanum@1"),
                Map.entry("lanthanum_crystal_from_slurry","lightestlamp:crystal_lanthanum@1"),
                Map.entry("lanthanum_dirty_dust_from_clump","lightestlamp:dirty_dust_lanthanum@1"),
                Map.entry("lanthanum_dirty_slurry_from_ore","lightestlamp:dirty_lanthanum@1000"),
                Map.entry("lanthanum_dirty_slurry_from_raw","lightestlamp:dirty_lanthanum@2000"),
                Map.entry("lanthanum_dust_from_dirty_dust","lightestlamp:lanthanum_dust@1"),
                Map.entry("lanthanum_ingot_crushing","lightestlamp:lanthanum_dust@1"),
                Map.entry("lanthanum_ore_enriching","lightestlamp:lanthanum_dust@2"),
                Map.entry("lanthanum_shard_from_crystal","lightestlamp:shard_lanthanum@1"),
                Map.entry("lanthanum_shard_from_ore","lightestlamp:shard_lanthanum@4"),
                Map.entry("lanthanum_shard_from_raw","lightestlamp:shard_lanthanum@8"),
                Map.entry("lanthanum_slurry_washing","lightestlamp:clean_lanthanum@1"),
                Map.entry("raw_lanthanum_enriching","lightestlamp:lanthanum_dust@4")
        );
        var actual=new HashMap<String,String>();
        for (var holder : event.getServer().getRecipeManager().getRecipes()) {
            var id=holder.id().identifier();
            if (!id.getNamespace().equals("lightestlamp") || !id.getPath().startsWith("compat/mekanism/")) continue;
            require(holder.value() instanceof MekanismRecipe,"Incorrect recipe type "+id);
            var recipe=(MekanismRecipe<?,?,?>)holder.value();
            List<?> outputs;
            if (recipe instanceof SingleInputRecipe single) {
                require(!single.getInput().hasNoMatchingInstances(),"Unusable ingredient "+id);
                outputs=single.getOutputDefinition(context);
            } else if (recipe instanceof TwoInputMekRecipe two) {
                require(!two.getInputA().hasNoMatchingInstances() && !two.getInputB().hasNoMatchingInstances(),"Unusable ingredients "+id);
                outputs=two.getOutputDefinition(context);
            }
            else throw new IllegalStateException("Unknown recipe type "+id);
            require(outputs.size()==1,"Unexpected output count "+id);
            Object result=outputs.getFirst();
            String output;
            if (result instanceof ItemStackTemplate stack)
                output=BuiltInRegistries.ITEM.getKey(stack.item().value())+"@"+stack.count();
            else if (result instanceof ChemicalStackTemplate stack)
                output=stack.chemical().unwrapKey().orElseThrow().identifier()+"@"+stack.amount();
            else throw new IllegalStateException("Unexpected output "+result);
            actual.put(id.getPath().substring("compat/mekanism/".length()),output);
        }
        require(actual.equals(expected),"Lanthanum recipe output mismatch: "+actual);
        System.out.println("OPTIONAL_MEKANISM_RESULT: fourItems=true twoSlurries=true completeRecipes="+actual.size()+" outputs=true");
        event.getServer().halt(false);
    }
}
