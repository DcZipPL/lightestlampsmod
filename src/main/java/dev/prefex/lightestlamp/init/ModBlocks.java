package dev.prefex.lightestlamp.init;

import dev.prefex.lightestlamp.blocks.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredBlock;
import dev.prefex.lightestlamp.Util;
import dev.prefex.lightestlamp.machine.gascentrifuge.GasCentrifugeBlock;

import java.util.List;

import static dev.prefex.lightestlamp.blocks.LightestLampBlock.Type.NORMAL;
import static dev.prefex.lightestlamp.blocks.LightestLampBlock.Type.UNDERWATER;

public class ModBlocks
{
    public static void init(IEventBus modEventBus){
        ModBlocks.BLOCKS.register(modEventBus);
    }

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Util.MOD_ID);
    public static final DeferredBlock<Block> LIGHT_AIR = BLOCKS.registerBlock("light_air", LightAirBlock::new);
    public static final DeferredBlock<Block> WATERLOGGABLE_LIGHT_AIR = BLOCKS.registerBlock("waterloggable_light_air", WaterLoggableLightAirBlock::new);
    public static final DeferredBlock<Block> CLEAR_LAMP = BLOCKS.registerBlock("clear_lamp", ClearLampBlock::new, () -> Block.Properties.ofFullCopy(Blocks.GLOWSTONE));
    public static final DeferredBlock<Block> ALPHA_LAMP = BLOCKS.registerBlock("alpha_lamp", p -> new LightestLampBlock(p, NORMAL, LightestLampBlock.Tier.ALPHA), () -> Block.Properties.ofFullCopy(Blocks.GLOWSTONE));
    public static final DeferredBlock<Block> BETA_LAMP = BLOCKS.registerBlock("beta_lamp", p -> new LightestLampBlock(p, NORMAL, LightestLampBlock.Tier.BETA), () -> Block.Properties.ofFullCopy(Blocks.GLOWSTONE));
    public static final DeferredBlock<Block> GAMMA_LAMP = BLOCKS.registerBlock("gamma_lamp", p -> new LightestLampBlock(p, NORMAL, LightestLampBlock.Tier.GAMMA), () -> Block.Properties.ofFullCopy(Blocks.GLOWSTONE));
    public static final DeferredBlock<Block> DELTA_LAMP = BLOCKS.registerBlock("delta_lamp", p -> new LightestLampBlock(p, NORMAL, LightestLampBlock.Tier.DELTA), () -> Block.Properties.ofFullCopy(Blocks.GLOWSTONE));
    public static final DeferredBlock<Block> EPSILON_LAMP = BLOCKS.registerBlock("epsilon_lamp", p -> new LightestLampBlock(p, NORMAL, LightestLampBlock.Tier.EPSILON), () -> Block.Properties.ofFullCopy(Blocks.GLOWSTONE));
    public static final DeferredBlock<Block> ZETA_LAMP = BLOCKS.registerBlock("zeta_lamp", p -> new LightestLampBlock(p, NORMAL, LightestLampBlock.Tier.ZETA), () -> Block.Properties.ofFullCopy(Blocks.GLOWSTONE));
    public static final DeferredBlock<Block> ETA_LAMP = BLOCKS.registerBlock("eta_lamp", p -> new LightestLampBlock(p, NORMAL, LightestLampBlock.Tier.ETA), () -> Block.Properties.ofFullCopy(Blocks.GLOWSTONE));
    public static final DeferredBlock<Block> OMEGA_LAMP = BLOCKS.registerBlock("omega_lamp", p -> new OmegaLampBlock(p, false), () -> Block.Properties.ofFullCopy(Blocks.GLOWSTONE));
    public static final DeferredBlock<Block> CLEAR_SEA_LANTERN = BLOCKS.registerBlock("clear_sea_lantern", p -> new LightestLampBlock(p, UNDERWATER, LightestLampBlock.Tier.ALPHA), () -> Block.Properties.ofFullCopy(Blocks.GLOWSTONE));
    public static final DeferredBlock<Block> DEEP_SEA_LANTERN = BLOCKS.registerBlock("deep_sea_lantern", p -> new LightestLampBlock(p, UNDERWATER, LightestLampBlock.Tier.BETA), () -> Block.Properties.ofFullCopy(Blocks.GLOWSTONE));
    public static final DeferredBlock<Block> OCEAN_LANTERN = BLOCKS.registerBlock("ocean_lantern", p -> new LightestLampBlock(p, UNDERWATER, LightestLampBlock.Tier.GAMMA), () -> Block.Properties.ofFullCopy(Blocks.GLOWSTONE));
    public static final DeferredBlock<Block> DEEP_OCEAN_LANTERN = BLOCKS.registerBlock("deep_ocean_lantern", p -> new LightestLampBlock(p, UNDERWATER, LightestLampBlock.Tier.DELTA), () -> Block.Properties.ofFullCopy(Blocks.GLOWSTONE));
    public static final DeferredBlock<Block> ABYSSAL_LANTERN = BLOCKS.registerBlock("abyssal_lantern", p -> new LightestLampBlock(p, UNDERWATER, LightestLampBlock.Tier.EPSILON), () -> Block.Properties.ofFullCopy(Blocks.GLOWSTONE));

    public static final DeferredBlock<Block> LUMINANT_ALPHA_LAMP = luminant("luminant_alpha_lamp", NORMAL, LightestLampBlock.Tier.ALPHA);
    public static final DeferredBlock<Block> LUMINANT_BETA_LAMP = luminant("luminant_beta_lamp", NORMAL, LightestLampBlock.Tier.BETA);
    public static final DeferredBlock<Block> LUMINANT_GAMMA_LAMP = luminant("luminant_gamma_lamp", NORMAL, LightestLampBlock.Tier.GAMMA);
    public static final DeferredBlock<Block> LUMINANT_DELTA_LAMP = luminant("luminant_delta_lamp", NORMAL, LightestLampBlock.Tier.DELTA);
    public static final DeferredBlock<Block> LUMINANT_EPSILON_LAMP = luminant("luminant_epsilon_lamp", NORMAL, LightestLampBlock.Tier.EPSILON);
    public static final DeferredBlock<Block> LUMINANT_ZETA_LAMP = luminant("luminant_zeta_lamp", NORMAL, LightestLampBlock.Tier.ZETA);
    public static final DeferredBlock<Block> LUMINANT_ETA_LAMP = luminant("luminant_eta_lamp", NORMAL, LightestLampBlock.Tier.ETA);
    public static final DeferredBlock<Block> LUMINANT_OMEGA_LAMP = BLOCKS.registerBlock("luminant_omega_lamp", p -> new OmegaLampBlock(p, true), () -> Block.Properties.ofFullCopy(Blocks.GLOWSTONE));
    public static final DeferredBlock<Block> LUMINANT_CLEAR_SEA_LANTERN = luminant("luminant_clear_sea_lantern", UNDERWATER, LightestLampBlock.Tier.ALPHA);
    public static final DeferredBlock<Block> LUMINANT_DEEP_SEA_LANTERN = luminant("luminant_deep_sea_lantern", UNDERWATER, LightestLampBlock.Tier.BETA);
    public static final DeferredBlock<Block> LUMINANT_OCEAN_LANTERN = luminant("luminant_ocean_lantern", UNDERWATER, LightestLampBlock.Tier.GAMMA);
    public static final DeferredBlock<Block> LUMINANT_DEEP_OCEAN_LANTERN = luminant("luminant_deep_ocean_lantern", UNDERWATER, LightestLampBlock.Tier.DELTA);
    public static final DeferredBlock<Block> LUMINANT_ABYSSAL_LANTERN = luminant("luminant_abyssal_lantern", UNDERWATER, LightestLampBlock.Tier.EPSILON);
    public static final List<DeferredBlock<Block>> LUMINANT_BLOCKS = List.of(
            LUMINANT_ALPHA_LAMP, LUMINANT_BETA_LAMP, LUMINANT_GAMMA_LAMP, LUMINANT_DELTA_LAMP,
            LUMINANT_EPSILON_LAMP, LUMINANT_ZETA_LAMP, LUMINANT_ETA_LAMP, LUMINANT_OMEGA_LAMP,
            LUMINANT_CLEAR_SEA_LANTERN, LUMINANT_DEEP_SEA_LANTERN, LUMINANT_OCEAN_LANTERN,
            LUMINANT_DEEP_OCEAN_LANTERN, LUMINANT_ABYSSAL_LANTERN
    );
    public static final DeferredBlock<Block> ALCHEMICAL_LAMP = BLOCKS.registerBlock("alchemical_lamp", AlchemicalLampBlock::new, () -> Block.Properties.ofFullCopy(Blocks.GLOWSTONE));
    //public static final DeferredBlock<Block> SPOTLIGHT = BLOCKS.register("spotlight", () -> new SpotlightBlock());

    //Other lamps
    public static final DeferredBlock<Block> JUNGLE_LANTERN = BLOCKS.register("jungle_lantern", id -> new JungleLanternBlock(keyedCopy(id, Blocks.OAK_LEAVES).sound(SoundType.GRASS)
            .strength(0.2f,1)));

    //Other Blocks

    public static final DeferredBlock<Block> NEON_TUBE_BLOCK = BLOCKS.register("neon_tube_block", id -> new GlowingRotatedPillarBlock(keyedCopy(id, Blocks.GLOWSTONE).sound(SoundType.GLASS)
            .strength(0.85f,1),10));
    public static final DeferredBlock<Block> ARGON_TUBE_BLOCK = BLOCKS.register("argon_tube_block", id -> new GlowingRotatedPillarBlock(keyedCopy(id, Blocks.GLOWSTONE).sound(SoundType.GLASS)
            .strength(0.85f,1),10));
    public static final DeferredBlock<Block> KRYPTON_TUBE_BLOCK = BLOCKS.register("krypton_tube_block", id -> new GlowingRotatedPillarBlock(keyedCopy(id, Blocks.GLOWSTONE).sound(SoundType.GLASS)
            .strength(0.85f,1),14));
    public static final DeferredBlock<Block> XENON_TUBE_BLOCK = BLOCKS.register("xenon_tube_block", id -> new GlowingRotatedPillarBlock(keyedCopy(id, Blocks.GLOWSTONE).sound(SoundType.GLASS)
            .strength(0.85f,1),14));
    public static final DeferredBlock<Block> RADON_TUBE_BLOCK = BLOCKS.register("radon_tube_block", id -> new GlowingRotatedPillarBlock(keyedCopy(id, Blocks.GLOWSTONE).sound(SoundType.GLASS)
            .strength(0.85f,1),15));
    public static final DeferredBlock<Block> VANTA_BLACK = BLOCKS.register("vanta_black", id -> new Block(keyedCopy(id, Blocks.WOOL.black()).sound(SoundType.WOOL)
            .strength(0.1f,1)));
    public static final DeferredBlock<Block> CURTAIN_BLOCK = BLOCKS.registerBlock("curtain_block", CurtainBlock::new, () -> Block.Properties.ofFullCopy(Blocks.WOOL.black()));
    public static final DeferredBlock<Block> LANTHANUM_ORE = BLOCKS.register("lanthanum_ore", id -> new Block(keyedCopy(id, Blocks.NETHERRACK).sound(SoundType.NETHERRACK)
            .strength(6.4f,1).requiresCorrectToolForDrops()));

    //Glowstones
    public static final DeferredBlock<Block> NEON_BLOCK = BLOCKS.register("neon_block", id -> new GlowingBlock(keyedCopy(id, Blocks.GLOWSTONE).sound(SoundType.GLASS)
            .strength(0.4f,1),15));
    public static final DeferredBlock<Block> ARGON_BLOCK = BLOCKS.register("argon_block", id -> new GlowingBlock(keyedCopy(id, Blocks.GLOWSTONE).sound(SoundType.GLASS)
            .strength(0.4f,1),15));
    public static final DeferredBlock<Block> KRYPTON_BLOCK = BLOCKS.register("krypton_block", id -> new GlowingBlock(keyedCopy(id, Blocks.GLOWSTONE).sound(SoundType.GLASS)
            .strength(0.4f,1),15));
    public static final DeferredBlock<Block> XENON_BLOCK = BLOCKS.register("xenon_block", id -> new GlowingBlock(keyedCopy(id, Blocks.GLOWSTONE).sound(SoundType.GLASS)
            .strength(0.4f,1),15));
    public static final DeferredBlock<Block> RADON_BLOCK = BLOCKS.register("radon_block", id -> new GlowingBlock(keyedCopy(id, Blocks.GLOWSTONE).sound(SoundType.GLASS)
            .strength(0.4f,1),15));
    public static final DeferredBlock<Block> GLOWING_GLASS_BLOCK = BLOCKS.registerBlock("glowing_glass_block", GlowingGlassBlock::new, () -> Block.Properties.ofFullCopy(Blocks.GLASS));
    public static final DeferredBlock<Block> GLOWSTONE_CENTRIFUGE = BLOCKS.register("gas_centrifuge", id -> new GasCentrifugeBlock(keyedCopy(id, Blocks.IRON_BLOCK).sound(SoundType.METAL)
    .strength(3,1).requiresCorrectToolForDrops()));

    public static final DeferredBlock<Block> OCC = BLOCKS.register("occ", id -> new OmegaChunkCleanerBlock(keyedCopy(id, Blocks.STRUCTURE_BLOCK)));

    private static Block.Properties keyedCopy(Identifier id, Block original) {
        return Block.Properties.ofFullCopy(original).setId(ResourceKey.create(Registries.BLOCK, id));
    }

    private static DeferredBlock<Block> luminant(String name, LightestLampBlock.Type type, LightestLampBlock.Tier tier) {
        return BLOCKS.registerBlock(name, p -> new LightestLampBlock(p, type, tier, true), () -> Block.Properties.ofFullCopy(Blocks.GLOWSTONE));
    }
}
