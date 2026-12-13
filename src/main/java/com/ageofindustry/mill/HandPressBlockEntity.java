package com.ageofindustry.mill;

import com.ageofindustry.recipe.MachineKind;
import com.ageofindustry.recipe.MachineRecipe;
import com.ageofindustry.registry.ModBlockEntities;
import com.ageofindustry.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;

/** Hand press (Early Dawn): same recipes as the Mechanical Press, but every press is done by the player. */
public class HandPressBlockEntity extends ManualMachineBlockEntity {
    public HandPressBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HAND_PRESS.get(), pos, state);
    }

    @Override
    protected MachineKind kind() { return ModRecipes.PRESSING; }

    @Override
    protected SoundEvent turnSound() { return SoundEvents.ANVIL_LAND; }

    /** 1 press per second of the powered recipe, at least 2. */
    @Override
    protected int turnsFor(MachineRecipe recipe) { return Math.max(2, recipe.time() / 20); }

    @Override
    protected float exhaustion() { return 0.3f; }
}
