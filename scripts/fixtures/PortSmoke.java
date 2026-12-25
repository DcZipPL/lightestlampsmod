package dev.prefex.lightestlamp.gametest;

import dev.prefex.lightestlamp.init.ModBlocks;
import dev.prefex.lightestlamp.init.ModMiscs;
import dev.prefex.lightestlamp.machine.gascentrifuge.GasCentrifugeBlockEntity;
import dev.prefex.lightestlamp.machine.gascentrifuge.GasCentrifugeRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import java.util.Set;
import java.util.stream.Collectors;

@Mod("lightestlamp_smoke")
public final class PortSmoke {
    private static final BlockPos EDGE = new BlockPos(8015,200,8008);
    private static final BlockPos ORDINARY = new BlockPos(8328,200,8328);
    private static final BlockPos LUMINANT = new BlockPos(8648,200,8648);
    private static final BlockPos MACHINE = new BlockPos(8664,200,8648);
    private static final int[][] FORCED = {{500,500},{501,500},{520,520},{540,540},{541,540}};
    private int tick, ready, started;
    private final boolean reopen = Boolean.getBoolean("fixture.reopen");

    public PortSmoke() {
        NeoForge.EVENT_BUS.addListener(this::tick);
    }

    private static void require(boolean value,String msg) {
        if (!value) throw new IllegalStateException(msg);
    }

    private static boolean managed(ServerLevel level,BlockPos pos) {
        var state=level.getBlockState(pos);
        return state.is(ModBlocks.LIGHT_AIR.get()) || state.is(ModBlocks.WATERLOGGABLE_LIGHT_AIR.get());
    }

    private static void enclose(ServerLevel level,BlockPos center) {
        for (Direction side : Direction.values())
            level.setBlockAndUpdate(center.relative(side),Blocks.STONE.defaultBlockState());
    }

    private void tick(ServerTickEvent.Post event) {
        ServerLevel level=event.getServer().overworld();
        if (++tick==1) for (int[] p:FORCED) level.setChunkForced(p[0],p[1],true);
        if (started==0) {
            boolean loaded=true;
            for (int[] p:FORCED) loaded &= level.getChunkSource().getChunkNow(p[0],p[1])!=null;
            ready=loaded?ready+1:0;
            if (ready!=40) {
                require(tick<600,"Fixture chunks did not load");
                return;
            }
            started=tick;
            var recipes=event.getServer().getRecipeManager().getRecipes().stream()
                    .filter(h -> h.value() instanceof GasCentrifugeRecipe)
                    .map(h -> h.id().identifier().getPath()).collect(Collectors.toSet());
            require(recipes.equals(Set.of("extracted/basic_filter","extracted/neon_filter","extracted/argon_filter",
                    "extracted/krypton_filter","extracted/xenon_filter","extracted/radon_filter")), "Missing/invalid centrifuge recipes: "+recipes);
            var allRecipes = event.getServer().getRecipeManager().getRecipes();
            require(allRecipes.stream().anyMatch(h -> h.id().identifier().toString().equals("minecraft:lanthanum_ingot_from_blasting_raw_lanthanum")),
                    "Missing lanthanum blasting recipe");
            var basic = allRecipes.stream().filter(h -> h.id().identifier().toString().equals("lightestlamp:extracted/basic_filter"))
                    .map(h -> (GasCentrifugeRecipe) h.value()).findFirst().orElseThrow();
            var outputs = basic.output();
            require(outputs.get(0).is(dev.prefex.lightestlamp.init.ModItems.NEON_DUST.get())
                    && outputs.get(1).is(dev.prefex.lightestlamp.init.ModItems.ARGON_DUST.get())
                    && outputs.get(2).is(dev.prefex.lightestlamp.init.ModItems.KRYPTON_PILE.get())
                    && outputs.get(3).isEmpty(), "Basic filter outputs changed");
            System.out.println("PORT_SMOKE_RECIPES: "+recipes+" basic="+outputs);
            if (!reopen) {
                var chunk=level.getChunkSource().getChunkNow(501,500);
                require(chunk.getSection(chunk.getSectionIndex(200)).hasOnlyAir(),"Adjacent test section was not empty");
                enclose(level,ORDINARY.east(3));
                enclose(level,LUMINANT.east(3));
                require(level.setBlockAndUpdate(EDGE,ModBlocks.LUMINANT_OMEGA_LAMP.get().defaultBlockState()),"Edge lamp placement");
                require(level.setBlockAndUpdate(ORDINARY,ModBlocks.OMEGA_LAMP.get().defaultBlockState()),"Ordinary lamp placement");
                require(level.setBlockAndUpdate(LUMINANT,ModBlocks.LUMINANT_OMEGA_LAMP.get().defaultBlockState()),"Luminant lamp placement");
                require(level.setBlockAndUpdate(MACHINE,ModBlocks.GLOWSTONE_CENTRIFUGE.get().defaultBlockState()),"Machine placement");
                var machine=(GasCentrifugeBlockEntity)level.getBlockEntity(MACHINE);
                require(machine!=null,"Missing machine block entity");
                machine.getEnergyStorage().setEnergy(1000);
                machine.setLiquidMode(2);
                // No input/fuel: buffer will remain unchanged between saves.
                require(machine.getLiquidMode()==2,"Default config disabled overclock");
                try(var tx=Transaction.openRoot()) {
                    require(machine.getEnergyStorage().insert(1000,tx)==286,"Overclock insertion rate");
                }
                require(machine.getEnergyStorage().getEnergyStored()==1000,"Probe did not roll back");
                machine.setChanged();
            }
            return;
        }
        int elapsed=tick-started;
        if (!reopen && elapsed==200) {
            boolean ordinaryDark=!managed(level,ORDINARY.east(3)) && level.getBrightness(LightLayer.BLOCK,ORDINARY.east(3))==0;
            boolean bright=managed(level,LUMINANT.east(3)) && level.getBrightness(LightLayer.BLOCK,LUMINANT.east(3))==15;
            boolean edge=managed(level,EDGE.east(3)) && level.getBrightness(LightLayer.BLOCK,EDGE.east(3))==15;
            System.out.println("PORT_SMOKE_LIGHT: ordinaryDark="+ordinaryDark+" luminantBright="+bright+" emptyAdjacentLit="+edge);
            require(ordinaryDark&&bright&&edge,"Lighting did not match expected behavior");
            level.removeBlock(LUMINANT,false);
        }
        if (elapsed==320 || (reopen && elapsed==120)) {
            boolean removed=level.getBlockState(LUMINANT.east(3)).is(Blocks.AIR)
                    && level.getBrightness(LightLayer.BLOCK,LUMINANT.east(3))==0;
            boolean edge=managed(level,EDGE.east(3)) && level.getBrightness(LightLayer.BLOCK,EDGE.east(3))==15;
            var machine=(GasCentrifugeBlockEntity)level.getBlockEntity(MACHINE);
            boolean power=machine!=null && machine.getEnergyStorage().getEnergyStored()==1000 && machine.getLiquidMode()==2;
            System.out.println("PORT_SMOKE_RESULT: reopen="+reopen+" removed="+removed+" unrelatedLamp="+edge+" power="+power);
            require(removed&&edge&&power,"Cleanup or machine persistence failed");
            event.getServer().halt(false);
        }
    }
}
