package dev.prefex.lightestlamp.compat.mekanism;

import dev.prefex.lightestlamp.Util;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class MekanismCompat {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Util.MOD_ID);
    public static final DeferredItem<Item> CRYSTAL_LANTHANUM = item("crystal_lanthanum");
    public static final DeferredItem<Item> SHARD_LANTHANUM = item("shard_lanthanum");
    public static final DeferredItem<Item> CLUMP_LANTHANUM = item("clump_lanthanum");
    public static final DeferredItem<Item> DIRTY_DUST_LANTHANUM = item("dirty_dust_lanthanum");

    // Mekanism 26.2 chemicals are datapack registry entries, see data/lightestlamp/mekanism/chemical.
    private MekanismCompat() {}

    public static void init(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    public static void addCreativeItems(CreativeModeTab.Output output) {
        ITEMS.getEntries().forEach(item -> output.accept(item.get()));
    }

    private static DeferredItem<Item> item(String name) {
        return ITEMS.registerSimpleItem(name);
    }
}
