package dev.prefex.lightestlamp.init;

import dev.prefex.lightestlamp.Util;
import dev.prefex.lightestlamp.items.FilterItem;
import dev.prefex.lightestlamp.items.LampBlockItem;
import dev.prefex.lightestlamp.items.StickAndBowlItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

public class ModItems
{
    public static void init(IEventBus modEventBus){
        ModBlocks.BLOCKS.getEntries().forEach(block ->
                ITEMS.registerItem(block.unwrapKey().orElseThrow().identifier().getPath(),
                        p -> new LampBlockItem(block.get(), p), Item.Properties::useBlockDescriptionPrefix));
        ModItems.ITEMS.register(modEventBus);
    }

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Util.MOD_ID);
    
    public static final DeferredItem<Item> CHORUS_FIBER = ITEMS.registerSimpleItem("chorus_fiber", p -> p.stacksTo(64));
    public static final DeferredItem<Item> GLOW_LICHEN_FIBER = ITEMS.registerSimpleItem("glow_lichen_fiber", p -> p.stacksTo(64));
    public static final DeferredItem<Item> RADON_DUST = ITEMS.registerSimpleItem("radon_dust", p -> p.stacksTo(64));
    public static final DeferredItem<Item> XENON_DUST = ITEMS.registerSimpleItem("xenon_dust", p -> p.stacksTo(64));
    public static final DeferredItem<Item> KRYPTON_DUST = ITEMS.registerSimpleItem("krypton_dust", p -> p.stacksTo(64));
    public static final DeferredItem<Item> ARGON_DUST = ITEMS.registerSimpleItem("argon_dust", p -> p.stacksTo(64));
    public static final DeferredItem<Item> NEON_DUST = ITEMS.registerSimpleItem("neon_dust", p -> p.stacksTo(64));
    public static final DeferredItem<Item> RADON_PILE = ITEMS.registerSimpleItem("radon_pile", p -> p.stacksTo(64));
    public static final DeferredItem<Item> XENON_PILE = ITEMS.registerSimpleItem("xenon_pile", p -> p.stacksTo(64));
    public static final DeferredItem<Item> KRYPTON_PILE = ITEMS.registerSimpleItem("krypton_pile", p -> p.stacksTo(64));
    public static final DeferredItem<Item> ARGON_PILE = ITEMS.registerSimpleItem("argon_pile", p -> p.stacksTo(64));
    public static final DeferredItem<Item> NEON_PILE = ITEMS.registerSimpleItem("neon_pile", p -> p.stacksTo(64));
    public static final DeferredItem<Item> GLASS_TUBE = ITEMS.registerSimpleItem("glass_tube", p -> p.stacksTo(64));
    public static final DeferredItem<Item> RADON_TUBE = ITEMS.registerSimpleItem("radon_tube", p -> p.stacksTo(64));
    public static final DeferredItem<Item> XENON_TUBE = ITEMS.registerSimpleItem("xenon_tube", p -> p.stacksTo(16));
    public static final DeferredItem<Item> KRYPTON_TUBE = ITEMS.registerSimpleItem("krypton_tube", p -> p.stacksTo(64));
    public static final DeferredItem<Item> ARGON_TUBE = ITEMS.registerSimpleItem("argon_tube", p -> p.stacksTo(64));
    public static final DeferredItem<Item> NEON_TUBE = ITEMS.registerSimpleItem("neon_tube", p -> p.stacksTo(64));
    public static final DeferredItem<Item> CARBON_NANOTUBE = ITEMS.registerSimpleItem("carbon_nanotube", p -> p.stacksTo(64));
    public static final DeferredItem<Item> LANTHANUM_MESH = ITEMS.registerSimpleItem("lanthanum_mesh", p -> p.stacksTo(16));
    public static final DeferredItem<Item> NETHERITE_MESH = ITEMS.registerSimpleItem("netherite_mesh", p -> p.stacksTo(16));
    public static final DeferredItem<Item> ALCHEMICAL_DUST = ITEMS.registerSimpleItem("alchemical_dust", p -> p.stacksTo(64));
    public static final DeferredItem<Item> STICKANDBOWL = ITEMS.registerItem("stickandbowl", StickAndBowlItem::new, p -> p.stacksTo(1));
    public static final DeferredItem<Item> BASIC_FILTER = ITEMS.registerItem("basic_filter", p -> new FilterItem(p, "tooltip.lightestlamp.basic_filter"), p -> p.stacksTo(1).durability(124));
    public static final DeferredItem<Item> NEON_FILTER = ITEMS.registerItem("neon_filter", p -> new FilterItem(p, "tooltip.lightestlamp.neon_filter"), p -> p.stacksTo(1).durability(118));
    public static final DeferredItem<Item> ARGON_FILTER = ITEMS.registerItem("argon_filter", p -> new FilterItem(p, "tooltip.lightestlamp.argon_filter"), p -> p.stacksTo(1).durability(105));
    public static final DeferredItem<Item> KRYPTON_FILTER = ITEMS.registerItem("krypton_filter", p -> new FilterItem(p, "tooltip.lightestlamp.krypton_filter"), p -> p.stacksTo(1).durability(83));
    public static final DeferredItem<Item> XENON_FILTER = ITEMS.registerItem("xenon_filter", p -> new FilterItem(p, "tooltip.lightestlamp.xenon_filter"), p -> p.stacksTo(1).durability(92));
    public static final DeferredItem<Item> RADON_FILTER = ITEMS.registerItem("radon_filter", p -> new FilterItem(p, "tooltip.lightestlamp.radon_filter"), p -> p.stacksTo(1).durability(62));
    public static final DeferredItem<Item> LANTHANUM_DUST = ITEMS.registerSimpleItem("lanthanum_dust", p -> p.stacksTo(64));
    public static final DeferredItem<Item> LANTHANUM_PILE = ITEMS.registerSimpleItem("lanthanum_pile", p -> p.stacksTo(64));
    public static final DeferredItem<Item> LANTHANUM_INGOT = ITEMS.registerSimpleItem("lanthanum_ingot", p -> p.stacksTo(64));
    public static final DeferredItem<Item> LANTHANUM_NUGGET = ITEMS.registerSimpleItem("lanthanum_nugget", p -> p.stacksTo(64));
    public static final DeferredItem<Item> RAW_LANTHANUM = ITEMS.registerSimpleItem("raw_lanthanum", p -> p.stacksTo(64));
    public static final DeferredItem<Item> LUMINANT_DUST = ITEMS.registerSimpleItem("luminant_dust", p -> p.stacksTo(64));
}
