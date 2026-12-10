package com.ageofindustry.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.List;

/**
 * Generic machine recipe: 1..3 sized ingredients (any slot order) -> one result, with processing time in ticks.
 * One instance class is shared by all machines; the {@link MachineKind} decides which machine uses it.
 */
public final class MachineRecipe implements Recipe<MachineRecipeInput> {
    private final MachineKind kind;
    private final List<SizedIngredient> inputs;
    private final ItemStack result;
    private final int time;

    public MachineRecipe(MachineKind kind, List<SizedIngredient> inputs, ItemStack result, int time) {
        this.kind = kind;
        this.inputs = inputs;
        this.result = result;
        this.time = Math.max(1, time);
    }

    public List<SizedIngredient> inputs() { return inputs; }
    public ItemStack result() { return result; }
    public int time() { return time; }

    /**
     * For every ingredient finds a distinct slot that satisfies it.
     * @return slot index per ingredient (same order as {@link #inputs()}), or null if the recipe does not match.
     */
    public int[] findSlots(MachineRecipeInput input) {
        int[] found = new int[inputs.size()];
        boolean[] used = new boolean[input.size()];
        for (int i = 0; i < inputs.size(); i++) {
            SizedIngredient need = inputs.get(i);
            int slot = -1;
            for (int s = 0; s < input.size(); s++) {
                ItemStack st = input.getItem(s);
                if (!used[s] && !st.isEmpty() && need.ingredient().test(st) && st.getCount() >= need.count()) {
                    slot = s;
                    break;
                }
            }
            if (slot < 0) return null;
            used[slot] = true;
            found[i] = slot;
        }
        return found;
    }

    @Override
    public boolean matches(MachineRecipeInput input, Level level) {
        return findSlots(input) != null;
    }

    @Override
    public ItemStack assemble(MachineRecipeInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        for (SizedIngredient s : inputs) list.add(s.ingredient());
        return list;
    }

    @Override
    public boolean isSpecial() {
        return true; // keep out of the vanilla recipe book
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return kind.serializer.get();
    }

    @Override
    public RecipeType<?> getType() {
        return kind.type.get();
    }

    public static class Serializer implements RecipeSerializer<MachineRecipe> {
        private final MapCodec<MachineRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, MachineRecipe> streamCodec;

        public Serializer(MachineKind kind) {
            this.codec = RecordCodecBuilder.mapCodec(inst -> inst.group(
                    SizedIngredient.FLAT_CODEC.listOf().fieldOf("ingredients").forGetter(MachineRecipe::inputs),
                    ItemStack.STRICT_CODEC.fieldOf("result").forGetter(MachineRecipe::result),
                    Codec.INT.optionalFieldOf("time", 100).forGetter(MachineRecipe::time)
            ).apply(inst, (in, res, t) -> new MachineRecipe(kind, in, res, t)));

            this.streamCodec = StreamCodec.composite(
                    SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()), MachineRecipe::inputs,
                    ItemStack.STREAM_CODEC, MachineRecipe::result,
                    ByteBufCodecs.VAR_INT, MachineRecipe::time,
                    (in, res, t) -> new MachineRecipe(kind, in, res, t));
        }

        @Override
        public MapCodec<MachineRecipe> codec() { return codec; }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, MachineRecipe> streamCodec() { return streamCodec; }
    }
}
