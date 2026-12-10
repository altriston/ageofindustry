package com.ageofindustry.recipe;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** One kind of machine recipe (crushing, pressing, ...). Holds its recipe type and serializer. */
public final class MachineKind {
    public final String name;
    public DeferredHolder<RecipeType<?>, RecipeType<MachineRecipe>> type;
    public DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MachineRecipe>> serializer;

    public MachineKind(String name) {
        this.name = name;
    }
}
