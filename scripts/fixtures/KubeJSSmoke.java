package dev.prefex.lightestlamp.gametest;

import dev.prefex.lightestlamp.init.ModItems;
import dev.prefex.lightestlamp.machine.gascentrifuge.GasCentrifugeRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod("lightestlamp_smoke")
public final class KubeJSSmoke {
    public KubeJSSmoke() { NeoForge.EVENT_BUS.addListener(this::tick); }
    private int tick;
    private static void require(boolean value,String msg) {
        if (!value) throw new IllegalStateException(msg);
    }
    private void tick(ServerTickEvent.Post event) {
        if (++tick!=20) return;
        require(ModList.get().isLoaded("kubejs"),"KubeJS not loaded");
        require(!ModList.get().isLoaded("mekanism"),"Fixture not isolated");
        var holder=event.getServer().getRecipeManager().getRecipes().stream()
                .filter(h -> h.id().identifier().toString().equals("lightestlamp:fixture/kubejs_schema"))
                .findFirst().orElseThrow(() -> new IllegalStateException("Custom KubeJS recipe absent"));
        require(holder.value() instanceof GasCentrifugeRecipe,"Wrong custom recipe type");
        var recipe=(GasCentrifugeRecipe)holder.value();
        require(recipe.filter().test(new ItemStack(ModItems.BASIC_FILTER.get()))
                && recipe.input().test(new ItemStack(Items.GLOWSTONE_DUST)),"Schema input changed");
        var outputs=recipe.output();
        require(outputs.get(0).is(Items.DIAMOND) && outputs.get(0).getCount()==3
                && outputs.get(1).isEmpty() && outputs.get(2).isEmpty() && outputs.get(3).isEmpty(),"Schema outputs changed: "+outputs);
        System.out.println("OPTIONAL_KUBEJS_RESULT: schema=true inputs=true diamondCount=3 emptyOptionalOutputs=true");
        event.getServer().halt(false);
    }
}
