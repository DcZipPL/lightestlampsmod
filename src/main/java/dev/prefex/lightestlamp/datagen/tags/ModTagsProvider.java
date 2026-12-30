package dev.prefex.lightestlamp.datagen.tags;

import dev.prefex.lightestlamp.Util;
import dev.prefex.lightestlamp.init.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModTagsProvider {
	public static class ModBlockTagsProvider extends BlockTagsProvider {

		public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, String modId) {
			super(output, lookupProvider, modId);
		}

		@Override
		protected void addTags(HolderLookup.@NotNull Provider pProvider) {
			this.tag(BlockTags.NEEDS_IRON_TOOL).add(ModBlocks.LANTHANUM_ORE.getKey());
			this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.LANTHANUM_ORE.getKey());
			this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.GLOWSTONE_CENTRIFUGE.getKey());
		}
	}
	public static class ModItemTagsProvider extends TagsProvider<Item> {
		public ModItemTagsProvider(PackOutput pOutput, CompletableFuture<HolderLookup.Provider> pLookupProvider, CompletableFuture<TagLookup<Block>> pBlockTags, String modId) {
			super(pOutput, Registries.ITEM, pLookupProvider);
		}

		@Override
		protected void addTags(HolderLookup.@NotNull Provider pProvider) {

		}
	}
}
