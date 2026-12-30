package dev.prefex.lightestlamp.gametest;

import dev.prefex.lightestlamp.init.ModBlocks;
import dev.prefex.lightestlamp.init.ModMiscs;
import dev.prefex.lightestlamp.init.ModItems;
import dev.prefex.lightestlamp.machine.gascentrifuge.GasCentrifugeBlockEntity;
import dev.prefex.lightestlamp.machine.gascentrifuge.GasCentrifugeRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import java.util.Set;
import java.util.List;
import java.util.stream.Collectors;

@Mod("lightestlamp_smoke")
public final class PortSmoke {
    private static final BlockPos EDGE = new BlockPos(8015,200,8008);
    private static final BlockPos ORDINARY = new BlockPos(8328,200,8328);
    private static final BlockPos LUMINANT = new BlockPos(8648,200,8648);
    private static final BlockPos MACHINE = new BlockPos(8664,200,8648);
    private static final BlockPos TRANSFER = MACHINE.above(4);
    private static final int[][] FORCED = {{500,500},{501,500},{520,520},{540,540},{541,540}};
    private int tick, ready, started;
    private boolean transferChecked;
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
            var oreId=net.minecraft.resources.Identifier.fromNamespaceAndPath("lightestlamp","lanthanum_ore");
            var ore=level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.FEATURE).getOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.FEATURE,oreId)).value();
            var placed=level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.PLACED_FEATURE).getOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PLACED_FEATURE,oreId)).value();
            require(ore instanceof net.minecraft.world.level.levelgen.feature.OreFeature feature && feature.size()==5 && feature.targetStates().size()==1 && feature.targetStates().getFirst().state().is(ModBlocks.LANTHANUM_ORE.get()) && feature.discardChanceOnAirExposure()==0 && placed.feature().value()==ore && placed.placement().size()==4 && placed.placement().getFirst() instanceof net.minecraft.world.level.levelgen.placement.CountPlacement count && count.count().minInclusive()==8 && count.count().maxInclusive()==8,"Lanthanum feature migration changed");
            System.out.println("PORT_SMOKE_ORE_FEATURE: size=5 count=8 target=true");
            var recipes=event.getServer().getRecipeManager().getRecipes().stream()
                    .filter(h -> h.value() instanceof GasCentrifugeRecipe)
                    .map(h -> h.id().identifier().getPath()).collect(Collectors.toSet());
            require(recipes.equals(Set.of("extracted/basic_filter","extracted/neon_filter","extracted/argon_filter",
                    "extracted/krypton_filter","extracted/xenon_filter","extracted/radon_filter")), "Missing/invalid centrifuge recipes: "+recipes);
            var allRecipes = event.getServer().getRecipeManager().getRecipes();
            for (String id : List.of("lightestlamp:lanthanum_ingot_ore", "lightestlamp:lanthanum_ingot_z")) {
                var smelting=allRecipes.stream().filter(h -> h.id().identifier().toString().equals(id)).findFirst().orElseThrow().value();
                require(smelting instanceof net.minecraft.world.item.crafting.AbstractCookingRecipe cooking && cooking.cookingTime()==200 && cooking.experience()==0,"Smelting defaults changed: "+id);
            }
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
                require(level.setBlockAndUpdate(TRANSFER,ModBlocks.GLOWSTONE_CENTRIFUGE.get().defaultBlockState()),"Transfer fixture placement");
                var transfer=(GasCentrifugeBlockEntity)level.getBlockEntity(TRANSFER);
                require(transfer!=null,"Missing transfer fixture");
                transfer.getEnergyStorage().setEnergy(19200);
                transfer.setLiquidMode(2);
                var top=level.getCapability(Capabilities.Item.BLOCK,TRANSFER,Direction.UP);
                var bottom=level.getCapability(Capabilities.Item.BLOCK,TRANSFER,Direction.DOWN);
                require(top!=null && top.size()==2 && bottom!=null && bottom.size()==4,"Sided item capabilities");
                var filter=ItemResource.of(ModItems.BASIC_FILTER.get());
                var fuel=ItemResource.of(Items.GLOWSTONE_DUST);
                try(var tx=Transaction.openRoot()) {
                    require(top.insert(0,fuel,1,tx)==0 && bottom.insert(0,filter,1,tx)==0,"Invalid sided insertion");
                    require(top.insert(0,filter,1,tx)==1 && top.insert(1,fuel,2,tx)==2,"Input insertion probe");
                }
                require(transfer.getItem(0).isEmpty() && transfer.getItem(1).isEmpty(),"Input rollback");
                try(var tx=Transaction.openRoot()) {
                    require(top.insert(0,filter,1,tx)==1 && top.insert(1,fuel,2,tx)==2,"Committed input");
                    tx.commit();
                }
            }
            return;
        }
        int elapsed=tick-started;
        if (!reopen && elapsed==10) {
            var transfer=(GasCentrifugeBlockEntity)level.getBlockEntity(TRANSFER);
            require(transfer!=null,"Missing active fixture");
            int progress=transfer.furnaceData.get(2), total=transfer.furnaceData.get(3);
            require(progress>0 && progress<total,"Fixture not actively processing: "+progress+"/"+total);
            var side=level.getCapability(Capabilities.Item.BLOCK,TRANSFER,Direction.NORTH);
            require(side!=null && side.size()==2,"Side capability missing");
            var filter=ItemResource.of(transfer.getItem(0));
            try(var tx=Transaction.openRoot()) {
                require(side.extract(0,filter,1,tx)==1 && transfer.getItem(0).isEmpty(),"Filter extraction probe");
                require(transfer.furnaceData.get(2)==0,"Filter extraction did not reset progress");
            }
            require(filter.matches(transfer.getItem(0)) && transfer.furnaceData.get(2)==progress
                    && transfer.furnaceData.get(3)==total,"Filter rollback lost active progress");
            System.out.println("PORT_SMOKE_ITEM_ROLLBACK: progress="+progress+" total="+total);
        }
        if (!reopen && elapsed>10 && !transferChecked) {
            var transfer=(GasCentrifugeBlockEntity)level.getBlockEntity(TRANSFER);
            require(transfer!=null,"Missing output fixture");
            if (!transfer.getItem(2).isEmpty()) {
                require(elapsed==40,"Rollback delayed active cycle: "+elapsed);
                require(transfer.getItem(2).is(ModItems.NEON_DUST.get()) && transfer.getItem(2).getCount()==1,"Wrong output");
                var bottom=level.getCapability(Capabilities.Item.BLOCK,TRANSFER,Direction.DOWN);
                var output=ItemResource.of(transfer.getItem(2));
                try(var tx=Transaction.openRoot()) {
                    require(bottom.extract(0,output,1,tx)==1 && transfer.getItem(2).isEmpty(),"Output extraction probe");
                }
                require(output.matches(transfer.getItem(2)) && transfer.getItem(2).getCount()==1,"Output rollback");
                try(var tx=Transaction.openRoot()) {
                    require(bottom.extract(0,output,1,tx)==1,"Output committed");
                    tx.commit();
                }
                require(transfer.getItem(2).isEmpty(),"Committed output not removed");
                transferChecked=true;
                System.out.println("PORT_SMOKE_ITEM_TRANSFER: committed=true rollback=true ticks="+elapsed);
                level.removeBlock(TRANSFER,false);
            }
            require(elapsed<120 || transferChecked,"Transfer fixture never produced output");
        }
        if (!reopen && elapsed==200) {
            require(transferChecked,"Sided transfer checks incomplete");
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
