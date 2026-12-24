package dev.prefex.lightestlamp.datagen;

import dev.prefex.lightestlamp.Util;
import dev.prefex.lightestlamp.init.ModBlocks;
import dev.prefex.lightestlamp.init.ModItems;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Collections;
import java.util.HashMap;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {

	private final RecipeOutput output;
    public ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
        this.output = output;
    }

    public static final class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }
        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new ModRecipeProvider(registries, output);
        }
        @Override
        public String getName() { return "Lightest Lamps recipes"; }
    }

	@Override
	protected void buildRecipes() {
        RecipeOutput pWriter = output;
		TagKey<Item> lanthanum_ingot = ItemTags.create(Identifier.fromNamespaceAndPath("c", "ingots/lanthanum"));
		TagKey<Item> lanthanum_nugget = ItemTags.create(Identifier.fromNamespaceAndPath("c", "nuggets/lanthanum"));

		shaped(RecipeCategory.MISC, ModBlocks.ABYSSAL_LANTERN.get())
				.define('L', ModBlocks.DEEP_OCEAN_LANTERN.get())
				.define('H', Items.HEART_OF_THE_SEA)
				.define('R', ModBlocks.XENON_TUBE_BLOCK.get())
				.pattern("RHR")
				.pattern("HLH")
				.pattern("RHR")
				.unlockedBy("has_deep_ocean_lantern", has(ModBlocks.DEEP_OCEAN_LANTERN.get()))
				.save(pWriter);
		// Skipped: ModItems.ALCHEMICAL_DUST.get()
		shaped(RecipeCategory.MISC, ModBlocks.ALCHEMICAL_LAMP.get())
				.define('D', ModItems.ALCHEMICAL_DUST.get())
				.define('L', ModBlocks.CLEAR_LAMP.get())
				.pattern("DDD")
				.pattern("DLD")
				.pattern("DDD")
				.unlockedBy("has_alchemical_dust", has(ModItems.ALCHEMICAL_DUST.get()))
				.save(pWriter);
		shaped(RecipeCategory.MISC, ModBlocks.ALPHA_LAMP.get())
				.define('L', ModBlocks.CLEAR_LAMP.get())
				.define('T', ModItems.NEON_TUBE.get())
				.pattern(" T ")
				.pattern("TLT")
				.pattern(" T ")
				.unlockedBy("has_clear_lamp", has(ModBlocks.CLEAR_LAMP.get()))
				.save(pWriter);
		shaped(RecipeCategory.MISC, ModBlocks.BETA_LAMP.get())
				.define('L', ModBlocks.ALPHA_LAMP.get())
				.define('B', ModBlocks.NEON_TUBE_BLOCK.get())
				.define('T', ModItems.NEON_TUBE.get())
				.pattern("TBT")
				.pattern("BLB")
				.pattern("TBT")
				.unlockedBy("has_alpha_lamp", has(ModBlocks.CLEAR_LAMP.get()))
				.save(pWriter);
		// Skipped: ModItems.CARBON_NANOTUBE.get()
		// Skipped: ModItems.CHORUS_FIBER.get()
		shaped(RecipeCategory.MISC, ModBlocks.CLEAR_LAMP.get())
				.define('L', Items.REDSTONE_LAMP)
				.define('G', Items.GLASS)
				.define('R', Items.REDSTONE_TORCH)
				.pattern(" G ")
				.pattern("GLG")
				.pattern(" R ")
				.unlockedBy("has_redstone_lamp_for_clear_lamp", has(Items.REDSTONE_LAMP))
				.save(pWriter);
		shaped(RecipeCategory.MISC, ModBlocks.CLEAR_SEA_LANTERN.get())
				.define('L', Items.SEA_LANTERN)
				.define('P', Items.PRISMARINE_CRYSTALS)
				.pattern("PPP")
				.pattern("PLP")
				.pattern("PPP")
				.unlockedBy("has_lantern_for_clear_lamp", has(Items.SEA_LANTERN))
				.save(pWriter);
		shaped(RecipeCategory.MISC, ModBlocks.DEEP_OCEAN_LANTERN.get())
				.define('L', ModBlocks.OCEAN_LANTERN.get())
				.define('T', ModItems.XENON_TUBE.get())
				.pattern(" T ")
				.pattern("TLT")
				.pattern(" T ")
				.unlockedBy("has_ocean_lantern", has(ModBlocks.OCEAN_LANTERN.get()))
				.save(pWriter);
		shaped(RecipeCategory.MISC, ModBlocks.DEEP_SEA_LANTERN.get())
				.define('L', ModBlocks.CLEAR_SEA_LANTERN.get())
				.define('T', ModItems.ARGON_TUBE.get())
				.define('H', Items.HEART_OF_THE_SEA)
				.pattern("TTT")
				.pattern("TLT")
				.pattern("THT")
				.unlockedBy("has_clear_lantern", has(ModBlocks.CLEAR_SEA_LANTERN.get()))
				.save(pWriter);
		shaped(RecipeCategory.MISC, ModBlocks.DELTA_LAMP.get())
				.define('L', ModBlocks.GAMMA_LAMP.get())
				.define('B', ModBlocks.ARGON_TUBE_BLOCK.get())
				.define('T', ModItems.ARGON_TUBE.get())
				.pattern("TBT")
				.pattern("BLB")
				.pattern("TBT")
				.unlockedBy("has_delta_lamp", has(ModBlocks.GAMMA_LAMP.get()))
				.save(pWriter);
		shaped(RecipeCategory.MISC, ModItems.GLASS_TUBE.get(),16)
				.define('G', Items.GLASS)
				.pattern(" GG")
				.pattern("GGG")
				.pattern("GG ")
				.unlockedBy("has_glass", has(Items.GLASS))
				.save(pWriter);
		shaped(RecipeCategory.MISC, ModBlocks.EPSILON_LAMP.get())
				.define('L', ModBlocks.DELTA_LAMP.get())
				.define('T', ModItems.KRYPTON_TUBE.get())
				.pattern(" T ")
				.pattern("TLT")
				.pattern(" T ")
				.unlockedBy("has_delta_lamp", has(ModBlocks.DELTA_LAMP.get()))
				.save(pWriter);
		shaped(RecipeCategory.MISC, ModBlocks.ETA_LAMP.get())
				.define('L', ModBlocks.ZETA_LAMP.get())
				.define('T', ModItems.RADON_TUBE.get())
				.pattern(" T ")
				.pattern("TLT")
				.pattern(" T ")
				.unlockedBy("has_zeta_lamp", has(ModBlocks.ZETA_LAMP.get()))
				.save(pWriter);
		shaped(RecipeCategory.MISC, ModBlocks.GAMMA_LAMP.get())
				.define('L', ModBlocks.BETA_LAMP.get())
				.define('T', ModItems.ARGON_TUBE.get())
				.pattern(" T ")
				.pattern("TLT")
				.pattern(" T ")
				.unlockedBy("has_beta_lamp", has(ModBlocks.BETA_LAMP.get()))
				.save(pWriter);
		shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.GLOWSTONE_CENTRIFUGE.get())
				.define('P', Blocks.PISTON)
				.define('T', ModItems.GLASS_TUBE.get())
				.define('I', lanthanum_ingot)
				.pattern("ITI")
				.pattern("IPI")
				.pattern("IPI")
				.unlockedBy("has_lanthanum_ingot", has(lanthanum_ingot))
				.save(pWriter);
		shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.GLOWING_GLASS_BLOCK.get())
				.define('G', Items.GLOWSTONE_DUST)
				.define('#', Blocks.GLASS)
				.pattern(" G ")
				.pattern("G#G")
				.pattern(" G ")
				.unlockedBy("has_glowstone_dust", has(Items.GLOWSTONE_DUST))
				.save(pWriter);
		// Skipped: ModBlocks.JUNGLE_LANTERN.get()
		// Skipped: ModItems.STICKANDBOWL.get()
		// Skipped: ModItems.STICKANDBOWL.get()
		SmithingTransformRecipeBuilder.smithing(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
				Ingredient.of(ModItems.LANTHANUM_MESH.get()),
				Ingredient.of(Items.NETHERITE_INGOT),
				RecipeCategory.MISC,
				ModItems.NETHERITE_MESH.get())
				.unlocks(ModItems.NETHERITE_MESH.getId().toString(),has(Items.NETHERITE_INGOT))
				.save(pWriter, ModItems.NETHERITE_MESH.getId().toString());

		shaped(RecipeCategory.MISC, ModItems.LANTHANUM_MESH.get())
				.define('N', lanthanum_nugget)
				.define('I', lanthanum_ingot)
				.pattern("N N")
				.pattern(" I ")
				.pattern("N N")
				.unlockedBy("has_lanthanum_ingot", has(lanthanum_ingot))
				.save(pWriter);
		shaped(RecipeCategory.MISC, ModBlocks.OCEAN_LANTERN.get())
				.define('L', ModBlocks.DEEP_SEA_LANTERN.get())
				.define('B', ModBlocks.KRYPTON_TUBE_BLOCK.get())
				.define('T', ModItems.KRYPTON_TUBE.get())
				.pattern("TBT")
				.pattern("BLB")
				.pattern("TBT")
				.unlockedBy("has_deep_sea_lantern", has(ModBlocks.DEEP_SEA_LANTERN.get()))
				.save(pWriter);
		shaped(RecipeCategory.MISC, ModBlocks.OMEGA_LAMP.get())
				.define('L', ModBlocks.ETA_LAMP.get())
				.define('B', ModBlocks.RADON_TUBE_BLOCK.get())
				.define('S', Items.NETHER_STAR)
				.pattern("BLB")
				.pattern("LSL")
				.pattern("BLB")
				.unlockedBy("has_eta_lamp", has(ModBlocks.ETA_LAMP.get()))
				.save(pWriter);
		shaped(RecipeCategory.MISC, ModBlocks.VANTA_BLACK.get(),16)
				.define('N', ModItems.CARBON_NANOTUBE.get())
				.pattern("NN")
				.pattern("NN")
				.unlockedBy("has_carbon_nanotube", has(ModItems.CARBON_NANOTUBE.get()))
				.save(pWriter);
		shaped(RecipeCategory.MISC, ModBlocks.ZETA_LAMP.get())
				.define('L', ModBlocks.EPSILON_LAMP.get())
				.define('B', ModBlocks.KRYPTON_BLOCK.get())
				.define('T', ModItems.KRYPTON_TUBE.get())
				.pattern("TBT")
				.pattern("BLB")
				.pattern("TBT")
				.unlockedBy("has_epsilon_lamp", has(ModBlocks.EPSILON_LAMP.get()))
				.save(pWriter);

		shaped(RecipeCategory.MISC, ModBlocks.CURTAIN_BLOCK.get(),16)
				.define('N', ModItems.CARBON_NANOTUBE.get())
				.define('W', ItemTags.WOOL)
				.pattern("NN")
				.pattern("NW")
				.pattern("NW")
				.unlockedBy("has_carbon_nanotube", has(ModItems.CARBON_NANOTUBE.get()))
				.save(pWriter);

		oreBlasting(Collections.singletonList(ModItems.RAW_LANTHANUM.get()), RecipeCategory.MISC, net.minecraft.world.item.crafting.CookingBookCategory.MISC,ModItems.LANTHANUM_INGOT.get(),1.0F, 200, "lanthanum_ingot");

		shapeless(RecipeCategory.MISC, ModItems.GLOW_LICHEN_FIBER.get())
				.requires(Items.GLOW_LICHEN)
				.unlockedBy("has_"+BuiltInRegistries.ITEM.getKey(Items.GLOW_LICHEN).getPath(), has(Items.GLOW_LICHEN))
				.save(pWriter);

		shapeless(RecipeCategory.MISC, ModItems.LANTHANUM_INGOT.get())
				.requires(ModItems.LANTHANUM_NUGGET.get(),9)
				.unlockedBy("has_"+ModItems.LANTHANUM_INGOT.getId().getPath(), has(lanthanum_ingot))
				.save(pWriter);
		shapeless(RecipeCategory.MISC, ModItems.LANTHANUM_NUGGET.get(),9)
				.requires(lanthanum_ingot)
				.unlockedBy("has_"+ModItems.LANTHANUM_NUGGET.getId().getPath(), has(ModItems.LANTHANUM_NUGGET.get()))
				.save(pWriter);

		// Group: Glowstone blocks
		HashMap<Block, Item> _glowstoneMap = new HashMap<>();
		_glowstoneMap.put(ModBlocks.NEON_BLOCK.get(),ModItems.NEON_DUST.get());
		_glowstoneMap.put(ModBlocks.ARGON_BLOCK.get(),ModItems.ARGON_DUST.get());
		_glowstoneMap.put(ModBlocks.KRYPTON_BLOCK.get(),ModItems.KRYPTON_DUST.get());
		_glowstoneMap.put(ModBlocks.XENON_BLOCK.get(),ModItems.XENON_DUST.get());
		_glowstoneMap.put(ModBlocks.RADON_BLOCK.get(),ModItems.RADON_DUST.get());
		_glowstoneMap.forEach((b,d)->{
			shaped(RecipeCategory.MISC, b)
					.define('D', d)
					.pattern("DD")
					.pattern("DD")
					.unlockedBy("has_"+ Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(d)).getPath(), has(d))
					.save(pWriter);
		});
		// End Group

		// Group: Block of Tubes
		HashMap<Block, Item> _tubeBlocksMap = new HashMap<>();
		_tubeBlocksMap.put(ModBlocks.NEON_TUBE_BLOCK.get(),ModItems.NEON_TUBE.get());
		_tubeBlocksMap.put(ModBlocks.ARGON_TUBE_BLOCK.get(),ModItems.ARGON_TUBE.get());
		_tubeBlocksMap.put(ModBlocks.KRYPTON_TUBE_BLOCK.get(),ModItems.KRYPTON_TUBE.get());
		_tubeBlocksMap.put(ModBlocks.XENON_TUBE_BLOCK.get(),ModItems.XENON_TUBE.get());
		_tubeBlocksMap.put(ModBlocks.RADON_TUBE_BLOCK.get(),ModItems.RADON_TUBE.get());
		_tubeBlocksMap.forEach((b,t)->{
			shaped(RecipeCategory.MISC, b)
					.define('T', t)
					.pattern("TT")
					.pattern("TT")
					.unlockedBy("has_"+ Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(t)).getPath(), has(t))
					.save(pWriter);
		});
		// End Group

		// Group: Tubes
		HashMap<Item, Item> _tubesMap = new HashMap<>();
		_tubesMap.put(ModItems.NEON_TUBE.get(),ModItems.NEON_DUST.get());
		_tubesMap.put(ModItems.ARGON_TUBE.get(),ModItems.ARGON_DUST.get());
		_tubesMap.put(ModItems.KRYPTON_TUBE.get(),ModItems.KRYPTON_DUST.get());
		_tubesMap.put(ModItems.XENON_TUBE.get(),ModItems.XENON_DUST.get());
		_tubesMap.put(ModItems.RADON_TUBE.get(),ModItems.RADON_DUST.get());
		_tubesMap.forEach((b,t)->{
			shaped(RecipeCategory.MISC, b)
					.define('T', t)
					.define('R', ModItems.GLASS_TUBE.get())
					.pattern(" T ")
					.pattern("TRT")
					.pattern(" T ")
					.unlockedBy("has_"+ Objects.requireNonNull(ModItems.GLASS_TUBE.getId()).getPath(), has(t))
					.save(pWriter);
		});
		// End Group

		// Group: Filters
		HashMap<Item, Item> _filtersMap = new HashMap<>();
		_filtersMap.put(Items.STRING,ModItems.BASIC_FILTER.get());
		_filtersMap.put(Items.PHANTOM_MEMBRANE,ModItems.NEON_FILTER.get());
		_filtersMap.put(ModItems.GLOW_LICHEN_FIBER.get(),ModItems.ARGON_FILTER.get());
		_filtersMap.put(ModItems.LANTHANUM_MESH.get(),ModItems.KRYPTON_FILTER.get());
		_filtersMap.put(ModItems.NETHERITE_MESH.get(),ModItems.XENON_FILTER.get());
		_filtersMap.put(ModItems.CHORUS_FIBER.get(),ModItems.RADON_FILTER.get());
		_filtersMap.forEach((i,o)->{
			shaped(RecipeCategory.MISC, o)
					.define('#', i)
					.define('B', lanthanum_ingot)
					.pattern(" B ")
					.pattern("B#B")
					.pattern(" B ")
					.unlockedBy("has_"+Objects.requireNonNull(lanthanum_ingot.registry().identifier()).getPath(), has(lanthanum_ingot))
					.save(pWriter);
		});
		// End Group

		// Group: Pile to Dust
		HashMap<Item, Item> _pileToDustMap = new HashMap<>();
		_pileToDustMap.put(ModItems.NEON_PILE.get(),ModItems.NEON_DUST.get());
		_pileToDustMap.put(ModItems.ARGON_PILE.get(),ModItems.ARGON_DUST.get());
		_pileToDustMap.put(ModItems.KRYPTON_PILE.get(),ModItems.KRYPTON_DUST.get());
		_pileToDustMap.put(ModItems.XENON_PILE.get(),ModItems.XENON_DUST.get());
		_pileToDustMap.put(ModItems.RADON_PILE.get(),ModItems.RADON_DUST.get());
		_pileToDustMap.put(ModItems.LANTHANUM_PILE.get(),ModItems.LANTHANUM_DUST.get());
		_pileToDustMap.forEach((i,o)->{
			shapeless(RecipeCategory.MISC, o)
					.requires(i,4)
					.unlockedBy("has_"+Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(i)).getPath(), has(lanthanum_ingot))
					.save(pWriter);
		});
		// End Group

		// Group: Dust to Pile
		_pileToDustMap.forEach((o,i)->{
			shapeless(RecipeCategory.MISC, o,4)
					.requires(i)
					.unlockedBy("has_"+Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(i)).getPath(), has(lanthanum_ingot))
					.save(pWriter);
		});
		// End Group

		addLuminantRecipes(pWriter);
	}

	private void addLuminantRecipes(RecipeOutput output) {
		conversion(output, ModBlocks.ALPHA_LAMP.get(), ModBlocks.LUMINANT_ALPHA_LAMP.get());
		conversion(output, ModBlocks.BETA_LAMP.get(), ModBlocks.LUMINANT_BETA_LAMP.get());
		conversion(output, ModBlocks.GAMMA_LAMP.get(), ModBlocks.LUMINANT_GAMMA_LAMP.get());
		conversion(output, ModBlocks.DELTA_LAMP.get(), ModBlocks.LUMINANT_DELTA_LAMP.get());
		conversion(output, ModBlocks.EPSILON_LAMP.get(), ModBlocks.LUMINANT_EPSILON_LAMP.get());
		conversion(output, ModBlocks.ZETA_LAMP.get(), ModBlocks.LUMINANT_ZETA_LAMP.get());
		conversion(output, ModBlocks.ETA_LAMP.get(), ModBlocks.LUMINANT_ETA_LAMP.get());
		conversion(output, ModBlocks.OMEGA_LAMP.get(), ModBlocks.LUMINANT_OMEGA_LAMP.get());
		conversion(output, ModBlocks.CLEAR_SEA_LANTERN.get(), ModBlocks.LUMINANT_CLEAR_SEA_LANTERN.get());
		conversion(output, ModBlocks.DEEP_SEA_LANTERN.get(), ModBlocks.LUMINANT_DEEP_SEA_LANTERN.get());
		conversion(output, ModBlocks.OCEAN_LANTERN.get(), ModBlocks.LUMINANT_OCEAN_LANTERN.get());
		conversion(output, ModBlocks.DEEP_OCEAN_LANTERN.get(), ModBlocks.LUMINANT_DEEP_OCEAN_LANTERN.get());
		conversion(output, ModBlocks.ABYSSAL_LANTERN.get(), ModBlocks.LUMINANT_ABYSSAL_LANTERN.get());

		shaped(RecipeCategory.MISC, ModBlocks.LUMINANT_BETA_LAMP.get())
				.define('L', ModBlocks.LUMINANT_ALPHA_LAMP.get()).define('B', ModBlocks.NEON_TUBE_BLOCK.get()).define('T', ModItems.NEON_TUBE.get())
				.pattern("TBT").pattern("BLB").pattern("TBT").unlockedBy("has_luminant_alpha_lamp", has(ModBlocks.LUMINANT_ALPHA_LAMP.get())).save(output);
		shaped(RecipeCategory.MISC, ModBlocks.LUMINANT_GAMMA_LAMP.get())
				.define('L', ModBlocks.LUMINANT_BETA_LAMP.get()).define('T', ModItems.ARGON_TUBE.get())
				.pattern(" T ").pattern("TLT").pattern(" T ").unlockedBy("has_luminant_beta_lamp", has(ModBlocks.LUMINANT_BETA_LAMP.get())).save(output);
		shaped(RecipeCategory.MISC, ModBlocks.LUMINANT_DELTA_LAMP.get())
				.define('L', ModBlocks.LUMINANT_GAMMA_LAMP.get()).define('B', ModBlocks.ARGON_TUBE_BLOCK.get()).define('T', ModItems.ARGON_TUBE.get())
				.pattern("TBT").pattern("BLB").pattern("TBT").unlockedBy("has_luminant_gamma_lamp", has(ModBlocks.LUMINANT_GAMMA_LAMP.get())).save(output);
		shaped(RecipeCategory.MISC, ModBlocks.LUMINANT_EPSILON_LAMP.get())
				.define('L', ModBlocks.LUMINANT_DELTA_LAMP.get()).define('T', ModItems.KRYPTON_TUBE.get())
				.pattern(" T ").pattern("TLT").pattern(" T ").unlockedBy("has_luminant_delta_lamp", has(ModBlocks.LUMINANT_DELTA_LAMP.get())).save(output);
		shaped(RecipeCategory.MISC, ModBlocks.LUMINANT_ZETA_LAMP.get())
				.define('L', ModBlocks.LUMINANT_EPSILON_LAMP.get()).define('B', ModBlocks.KRYPTON_BLOCK.get()).define('T', ModItems.KRYPTON_TUBE.get())
				.pattern("TBT").pattern("BLB").pattern("TBT").unlockedBy("has_luminant_epsilon_lamp", has(ModBlocks.LUMINANT_EPSILON_LAMP.get())).save(output);
		shaped(RecipeCategory.MISC, ModBlocks.LUMINANT_ETA_LAMP.get())
				.define('L', ModBlocks.LUMINANT_ZETA_LAMP.get()).define('T', ModItems.RADON_TUBE.get())
				.pattern(" T ").pattern("TLT").pattern(" T ").unlockedBy("has_luminant_zeta_lamp", has(ModBlocks.LUMINANT_ZETA_LAMP.get())).save(output);
		shaped(RecipeCategory.MISC, ModBlocks.LUMINANT_OMEGA_LAMP.get())
				.define('L', ModBlocks.LUMINANT_ETA_LAMP.get()).define('B', ModBlocks.RADON_TUBE_BLOCK.get()).define('S', Items.NETHER_STAR)
				.pattern("BLB").pattern("LSL").pattern("BLB").unlockedBy("has_luminant_eta_lamp", has(ModBlocks.LUMINANT_ETA_LAMP.get())).save(output);

		shaped(RecipeCategory.MISC, ModBlocks.LUMINANT_DEEP_SEA_LANTERN.get())
				.define('L', ModBlocks.LUMINANT_CLEAR_SEA_LANTERN.get()).define('T', ModItems.ARGON_TUBE.get()).define('H', Items.HEART_OF_THE_SEA)
				.pattern("TTT").pattern("TLT").pattern("THT").unlockedBy("has_luminant_clear_sea_lantern", has(ModBlocks.LUMINANT_CLEAR_SEA_LANTERN.get())).save(output);
		shaped(RecipeCategory.MISC, ModBlocks.LUMINANT_OCEAN_LANTERN.get())
				.define('L', ModBlocks.LUMINANT_DEEP_SEA_LANTERN.get()).define('B', ModBlocks.KRYPTON_TUBE_BLOCK.get()).define('T', ModItems.KRYPTON_TUBE.get())
				.pattern("TBT").pattern("BLB").pattern("TBT").unlockedBy("has_luminant_deep_sea_lantern", has(ModBlocks.LUMINANT_DEEP_SEA_LANTERN.get())).save(output);
		shaped(RecipeCategory.MISC, ModBlocks.LUMINANT_DEEP_OCEAN_LANTERN.get())
				.define('L', ModBlocks.LUMINANT_OCEAN_LANTERN.get()).define('T', ModItems.XENON_TUBE.get())
				.pattern(" T ").pattern("TLT").pattern(" T ").unlockedBy("has_luminant_ocean_lantern", has(ModBlocks.LUMINANT_OCEAN_LANTERN.get())).save(output);
		shaped(RecipeCategory.MISC, ModBlocks.LUMINANT_ABYSSAL_LANTERN.get())
				.define('L', ModBlocks.LUMINANT_DEEP_OCEAN_LANTERN.get()).define('H', Items.HEART_OF_THE_SEA).define('R', ModBlocks.XENON_TUBE_BLOCK.get())
				.pattern("RHR").pattern("HLH").pattern("RHR").unlockedBy("has_luminant_deep_ocean_lantern", has(ModBlocks.LUMINANT_DEEP_OCEAN_LANTERN.get())).save(output);
	}

	private void conversion(RecipeOutput output, Block base, Block luminant) {
		String path = Objects.requireNonNull(BuiltInRegistries.BLOCK.getKey(luminant)).getPath();
		shapeless(RecipeCategory.MISC, luminant)
				.requires(base).requires(ModItems.LUMINANT_DUST.get())
				.unlockedBy("has_" + Objects.requireNonNull(BuiltInRegistries.BLOCK.getKey(base)).getPath(), has(base))
				.save(output, net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, Identifier.fromNamespaceAndPath(Util.MOD_ID, path + "_conversion")));
	}
}
