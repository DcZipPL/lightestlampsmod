package dev.prefex.lightestlamp.machine.gascentrifuge;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.prefex.lightestlamp.init.ModMiscs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public record GasCentrifugeRecipe(
        Ingredient filter,
        Ingredient input,
        Optional<ItemStackTemplate> first,
        Optional<ItemStackTemplate> second,
        Optional<ItemStackTemplate> third,
        Optional<ItemStackTemplate> fourth
) implements Recipe<GasCentrifugeRecipe.Input> {
    @Override
    public boolean matches(Input input, Level level) {
        return filter.test(input.filter()) && this.input.test(input.fuel());
    }

    @Override
    public ItemStack assemble(Input input) {
        return create(first);
    }

    public ItemStack[] assemble() {
        return output().toArray(ItemStack[]::new);
    }

    public List<ItemStack> output() {
        return List.of(create(first), create(second), create(third), create(fourth));
    }

    // Recipes are decoded before item components are bound. Create actual stacks at use time.
    private static ItemStack create(Optional<ItemStackTemplate> template) {
        return template.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
    }

    @Override
    public boolean isSpecial() { return true; }

    @Override
    public boolean showNotification() { return false; }

    @Override
    public String group() { return ""; }

    @Override
    public PlacementInfo placementInfo() { return PlacementInfo.NOT_PLACEABLE; }

    @Override
    public RecipeBookCategory recipeBookCategory() { return RecipeBookCategories.FURNACE_MISC; }

    @Override
    public RecipeSerializer<GasCentrifugeRecipe> getSerializer() {
        return ModMiscs.GLOWSTONE_CENTRIFUGE_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<GasCentrifugeRecipe> getType() {
        return ModMiscs.GLOWSTONE_CENTRIFUGE_RECIPE_TYPE.get();
    }

    public record Input(ItemStack filter, ItemStack fuel) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return switch (index) {
                case 0 -> filter;
                case 1 -> fuel;
                default -> throw new IndexOutOfBoundsException(index);
            };
        }

        @Override
        public int size() {
            return 2;
        }
    }

    public static final class Serializer {
        private static final MapCodec<GasCentrifugeRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC.fieldOf("filter").forGetter(GasCentrifugeRecipe::filter),
                Ingredient.CODEC.fieldOf("input").forGetter(GasCentrifugeRecipe::input),
                ItemStackTemplate.CODEC.optionalFieldOf("first").forGetter(GasCentrifugeRecipe::first),
                ItemStackTemplate.CODEC.optionalFieldOf("second").forGetter(GasCentrifugeRecipe::second),
                ItemStackTemplate.CODEC.optionalFieldOf("third").forGetter(GasCentrifugeRecipe::third),
                ItemStackTemplate.CODEC.optionalFieldOf("fourth").forGetter(GasCentrifugeRecipe::fourth)
        ).apply(instance, GasCentrifugeRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, GasCentrifugeRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, GasCentrifugeRecipe::filter,
                Ingredient.CONTENTS_STREAM_CODEC, GasCentrifugeRecipe::input,
                ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), GasCentrifugeRecipe::first,
                ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), GasCentrifugeRecipe::second,
                ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), GasCentrifugeRecipe::third,
                ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), GasCentrifugeRecipe::fourth,
                GasCentrifugeRecipe::new
        );

        public static RecipeSerializer<GasCentrifugeRecipe> create() {
            return new RecipeSerializer<>(CODEC, STREAM_CODEC);
        }
    }
}
