package com.ageofindustry.registry;

import com.ageofindustry.AgeOfIndustry;
import com.ageofindustry.recipe.MachineKind;
import com.ageofindustry.recipe.MachineRecipe;
import com.ageofindustry.recipe.MachineRecipeInput;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Optional;

public class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, AgeOfIndustry.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, AgeOfIndustry.MODID);

    public static final MachineKind CRUSHING = kind("crushing");     // Crusher
    public static final MachineKind PRESSING = kind("pressing");     // Mechanical Press
    public static final MachineKind ALLOYING = kind("alloying");     // Alloy Furnace
    public static final MachineKind GRINDING = kind("grinding");     // Industrial Grinder
    public static final MachineKind ASSEMBLING = kind("assembling"); // Assembler

    private static MachineKind kind(String name) {
        MachineKind k = new MachineKind(name);
        k.type = TYPES.register(name, () -> RecipeType.<MachineRecipe>simple(
                ResourceLocation.fromNamespaceAndPath(AgeOfIndustry.MODID, name)));
        k.serializer = SERIALIZERS.register(name, () -> new MachineRecipe.Serializer(k));
        return k;
    }

    public static Optional<RecipeHolder<MachineRecipe>> find(Level level, MachineKind kind, MachineRecipeInput input) {
        return level.getRecipeManager().getRecipeFor(kind.type.get(), input, level);
    }
}
