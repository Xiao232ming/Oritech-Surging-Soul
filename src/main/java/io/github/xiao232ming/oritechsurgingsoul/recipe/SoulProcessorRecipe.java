package io.github.xiao232ming.oritechsurgingsoul.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import io.github.xiao232ming.oritechsurgingsoul.OritechSurgingSoul;

/** JSON-driven recipe for the Soul Processor. Energy is total FE per craft. */
public record SoulProcessorRecipe(Ingredient ingredient, ItemStackTemplate result, int soulCost,
                                  int energyCost, int duration) implements Recipe<SoulProcessorRecipe.Input> {
    public static final RecipeType<SoulProcessorRecipe> TYPE = new RecipeType<>() {
        @Override
        public String toString() {
            return OritechSurgingSoul.MOD_ID + ":soul_processor";
        }
    };

    public static final RecipeSerializer<SoulProcessorRecipe> SERIALIZER;

    static {
        com.mojang.serialization.MapCodec<SoulProcessorRecipe> codec = RecordCodecBuilder.<SoulProcessorRecipe>mapCodec(instance -> instance.group(
                Ingredient.CODEC.fieldOf("ingredient").forGetter(SoulProcessorRecipe::ingredient),
                ItemStackTemplate.CODEC.fieldOf("result").forGetter(SoulProcessorRecipe::result),
                Codec.INT.fieldOf("soul_cost").forGetter(SoulProcessorRecipe::soulCost),
                Codec.INT.fieldOf("energy_cost").forGetter(SoulProcessorRecipe::energyCost),
                Codec.INT.optionalFieldOf("duration", 100).forGetter(SoulProcessorRecipe::duration)
        ).apply(instance, (ingredient, result, soulCost, energyCost, duration) ->
                new SoulProcessorRecipe(ingredient, result, soulCost, energyCost, duration)));
        StreamCodec<RegistryFriendlyByteBuf, SoulProcessorRecipe> streamCodec = new StreamCodec<>() {
            @Override
            public SoulProcessorRecipe decode(RegistryFriendlyByteBuf buffer) {
                return new SoulProcessorRecipe(
                        Ingredient.CONTENTS_STREAM_CODEC.decode(buffer),
                        ItemStackTemplate.STREAM_CODEC.decode(buffer),
                        ByteBufCodecs.VAR_INT.decode(buffer),
                        ByteBufCodecs.VAR_INT.decode(buffer),
                        ByteBufCodecs.VAR_INT.decode(buffer));
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buffer, SoulProcessorRecipe recipe) {
                Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.ingredient());
                ItemStackTemplate.STREAM_CODEC.encode(buffer, recipe.result());
                ByteBufCodecs.VAR_INT.encode(buffer, recipe.soulCost());
                ByteBufCodecs.VAR_INT.encode(buffer, recipe.energyCost());
                ByteBufCodecs.VAR_INT.encode(buffer, recipe.duration());
            }
        };
        SERIALIZER = new RecipeSerializer<>(codec, streamCodec);
    }

    public SoulProcessorRecipe {
        if (soulCost < 0 || energyCost < 0 || duration < 1)
            throw new IllegalArgumentException("Soul Processor recipe costs must be non-negative and duration must be positive");
    }

    @Override
    public boolean matches(Input input, Level level) {
        return ingredient.test(input.stack());
    }

    @Override
    public ItemStack assemble(Input input) {
        return result.create();
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public RecipeSerializer<? extends Recipe<Input>> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<? extends Recipe<Input>> getType() {
        return TYPE;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return new RecipeBookCategory();
    }

    public record Input(ItemStack stack) implements net.minecraft.world.item.crafting.RecipeInput {
        @Override
        public ItemStack getItem(int slot) {
            return slot == 0 ? stack : ItemStack.EMPTY;
        }

        @Override
        public int size() {
            return 1;
        }
    }
}
