package dev.prefex.lightestlamp.gametest;

import dev.prefex.lightestlamp.init.ModBlocks;
import dev.prefex.lightestlamp.init.ModItems;
import dev.prefex.lightestlamp.machine.gascentrifuge.GasCentrifugeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// Same fixture compiled against the actual 6.1.0 jar and the new port.
// The only world modified is the disposable CI save.
@Mod("lightestlamp_smoke")
public final class WorldUpgrade {
    private static final BlockPos DRY = new BlockPos(8328,200,8328);
    private static final BlockPos WET = new BlockPos(8648,200,8648);
    private static final BlockPos KEEP = new BlockPos(8968,200,8968);
    private static final BlockPos MACHINE = new BlockPos(9288,200,9288);
    private static final BlockPos PROCESSOR = MACHINE.above(4);
    private static final int[][] FORCED = {{520,520},{540,540},{560,560},{580,580}};
    private final String stage = System.getProperty("fixture.stage");
    private int tick, ready, started;
    private boolean processed, timingAnomaly;
    private int firstProgressTick=-1, previousProgress, activeTicks, stalledTicks;

    public WorldUpgrade() { NeoForge.EVENT_BUS.addListener(this::tick); }
    private static void require(boolean value,String msg) {
        if (!value) throw new IllegalStateException(msg);
    }
    private static boolean managed(ServerLevel level,BlockPos pos) {
        var state=level.getBlockState(pos);
        return state.is(ModBlocks.LIGHT_AIR.get()) || state.is(ModBlocks.WATERLOGGABLE_LIGHT_AIR.get());
    }
    private static boolean lit(ServerLevel level,BlockPos lamp) {
        return managed(level,lamp.east(3)) && level.getBrightness(LightLayer.BLOCK,lamp.east(3))==15;
    }
    private static boolean dark(ServerLevel level,BlockPos lamp) {
        return !managed(level,lamp.east(3)) && level.getBrightness(LightLayer.BLOCK,lamp.east(3))==0;
    }
    private static boolean water(ServerLevel level,BlockPos p) {
        return level.getFluidState(p).is(Fluids.WATER) && level.getFluidState(p).isSource();
    }
    private static void enclose(ServerLevel level,BlockPos center) {
        for (Direction side:Direction.values())
            level.setBlockAndUpdate(center.relative(side),Blocks.STONE.defaultBlockState());
    }
    private static void placeDry(ServerLevel level,BlockPos lamp) {
        enclose(level,lamp.east(3));
        require(level.setBlockAndUpdate(lamp,ModBlocks.LUMINANT_OMEGA_LAMP.get().defaultBlockState()),"Dry lamp placement");
    }
    private void tick(ServerTickEvent.Post event) {
        ServerLevel over=event.getServer().overworld();
        ServerLevel nether=event.getServer().getLevel(Level.NETHER);
        require(nether!=null,"Missing Nether");
        if (++tick==1) {
            for (int[] p:FORCED) over.setChunkForced(p[0],p[1],true);
            nether.setChunkForced(520,520,true);
        }
        if (started==0) {
            boolean loaded=nether.getChunkSource().getChunkNow(520,520)!=null;
            for (int[] p:FORCED) loaded &= over.getChunkSource().getChunkNow(p[0],p[1])!=null;
            ready=loaded?ready+1:0;
            if (ready!=40) {
                require(tick<1000,"Fixture chunks did not load");
                return;
            }
            started=tick;
            int traversal=dev.prefex.lightestlamp.Config.LIGHT_TRAVERSAL_BUDGET.get();
            int mutation=dev.prefex.lightestlamp.Config.LIGHT_MUTATION_BUDGET.get();
            int debounce=dev.prefex.lightestlamp.Config.LIGHT_TOPOLOGY_DEBOUNCE.get();
            require(traversal==8192 && mutation==256 && debounce==7,"Legacy world config not restored");
            System.out.println("WORLD_MIGRATION_CONFIG: stage="+stage+" traversal="+traversal+" mutation="+mutation+" debounce="+debounce);
            if (stage.equals("seed")) {
                placeDry(over,DRY);
                placeDry(over,KEEP);
                placeDry(nether,DRY);
                enclose(over,WET.east(3));
                over.setBlockAndUpdate(WET.east(3),Blocks.WATER.defaultBlockState());
                require(over.setBlockAndUpdate(WET,ModBlocks.LUMINANT_ABYSSAL_LANTERN.get().defaultBlockState()),"Wet lamp placement");
                require(over.setBlockAndUpdate(MACHINE,ModBlocks.GLOWSTONE_CENTRIFUGE.get().defaultBlockState()),"Machine placement");
                var machine=(GasCentrifugeBlockEntity)over.getBlockEntity(MACHINE);
                require(machine!=null,"Missing machine");
                machine.getEnergyStorage().setEnergy(12345);
                machine.setLiquidMode(2);
                machine.setChanged();
            }
            return;
        }
        int elapsed=tick-started;
        if (!stage.equals("restart") && elapsed==1) {
            require(over.setBlockAndUpdate(PROCESSOR,ModBlocks.GLOWSTONE_CENTRIFUGE.get().defaultBlockState()),"Processing machine placement");
            var processor=(GasCentrifugeBlockEntity)over.getBlockEntity(PROCESSOR);
            require(processor!=null,"Missing processing machine");
            processor.getEnergyStorage().setEnergy(19200);
            processor.setLiquidMode(2);
            processor.setItem(0,new ItemStack(ModItems.BASIC_FILTER.get()));
            processor.setItem(1,new ItemStack(Items.GLOWSTONE_DUST,2));
            processor.setChanged();
        }
        if (!stage.equals("restart") && elapsed>1 && !processed) {
            var processor=(GasCentrifugeBlockEntity)over.getBlockEntity(PROCESSOR);
            require(processor!=null,"Missing processing machine");
            int progress=processor.furnaceData.get(2);
            if (processor.getItem(2).isEmpty()) {
                if (progress>previousProgress) {
                    if (progress!=previousProgress+1) {
                        timingAnomaly=true;
                        System.out.println("CENTRIFUGE_TIMING_ANOMALY: skipped "+previousProgress+" -> "+progress);
                    }
                    if (firstProgressTick<0) firstProgressTick=elapsed;
                    activeTicks++;
                } else if (firstProgressTick>=0) {
                    if (progress!=previousProgress) {
                        timingAnomaly=true;
                        System.out.println("CENTRIFUGE_TIMING_ANOMALY: regressed "+previousProgress+" -> "+progress);
                    }
                    stalledTicks++;
                }
                previousProgress=progress;
            }
            if (!processor.getItem(2).isEmpty()) {
                // Initial placement may precede the first block-entity tick.
                // Count progress increments, then the actual completion tick.
                activeTicks++;
                System.out.println("CENTRIFUGE_TIMING: placement_to_output="+(elapsed-1)
                        +" first_progress="+(firstProgressTick-1)+" active_ticks="+activeTicks
                        +" stalled_ticks="+stalledTicks+" prior_progress="+previousProgress);
                boolean uninterrupted=!timingAnomaly && firstProgressTick>=0 && previousProgress==39 && activeTicks==40
                        && stalledTicks==0 && elapsed-firstProgressTick+1==activeTicks;
                System.out.println("CENTRIFUGE_ACTIVE_CYCLE: uninterrupted="+uninterrupted);
                require(processor.getItem(2).is(ModItems.NEON_DUST.get())&&processor.getItem(2).getCount()==1
                        &&processor.getItem(3).is(ModItems.ARGON_DUST.get())&&processor.getItem(3).getCount()==1
                        &&processor.getItem(4).is(ModItems.KRYPTON_PILE.get())&&processor.getItem(4).getCount()==1
                        &&processor.getItem(5).isEmpty(),"Unexpected actual recipe output");
                require(processor.getItem(0).getDamageValue()==1 && processor.getItem(1).getCount()==1,"Filter/fuel usage differs");
                System.out.println("CENTRIFUGE_PARITY: active_ticks="+activeTicks+" energy="+processor.getEnergyStorage().getEnergyStored()
                        +" fuel="+processor.getItem(1).getCount()+" damage="+processor.getItem(0).getDamageValue());
                processed=true;
                over.removeBlock(PROCESSOR,false);
            }
            require(elapsed<120 || processed,"No completed centrifuge cycle");
        }
        if (elapsed==320 && !stage.equals("restart")) {
            require(processed,"Processing fixture incomplete");
            boolean dry=lit(over,DRY), wet=lit(over,WET)&&water(over,WET.east(3)),
                    other=lit(over,KEEP), dimension=lit(nether,DRY);
            var machine=(GasCentrifugeBlockEntity)over.getBlockEntity(MACHINE);
            boolean power=machine!=null&&machine.getEnergyStorage().getEnergyStored()==12345&&machine.getLiquidMode()==2;
            System.out.println("WORLD_MIGRATION_READY: stage="+stage+" dry="+dry+" wet="+wet+" retained="+other+" nether="+dimension+" power="+power);
            require(dry&&wet&&other&&dimension&&power,"Old or migrated saved blocks/energy failed");
            if (stage.equals("seed")) { event.getServer().halt(false); return; }
            over.removeBlock(DRY,false);
            over.removeBlock(WET,false);
            nether.removeBlock(DRY,false);
        }
        if (elapsed==480 || (stage.equals("restart")&&elapsed==160)) {
            boolean dry=dark(over,DRY)&&over.getBlockState(DRY.east(3)).is(Blocks.AIR);
            boolean wet=dark(over,WET)&&water(over,WET.east(3));
            boolean other=lit(over,KEEP), dimension=dark(nether,DRY)&&nether.getBlockState(DRY.east(3)).is(Blocks.AIR);
            var machine=(GasCentrifugeBlockEntity)over.getBlockEntity(MACHINE);
            boolean power=machine!=null&&machine.getEnergyStorage().getEnergyStored()==12345&&machine.getLiquidMode()==2;
            System.out.println("WORLD_MIGRATION_DONE: stage="+stage+" dry="+dry+" wet="+wet+" retained="+other+" nether="+dimension+" power="+power);
            require(dry&&wet&&other&&dimension&&power,"Upgrade cleanup or persistence failed");
            event.getServer().halt(false);
        }
    }
}
