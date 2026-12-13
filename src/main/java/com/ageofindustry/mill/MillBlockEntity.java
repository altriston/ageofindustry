package com.ageofindustry.mill;

import com.ageofindustry.recipe.MachineKind;
import com.ageofindustry.registry.ModBlockEntities;
import com.ageofindustry.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;

/** Hand-cranked mill (Primitive Age). One crank turn per recipe "time" unit. */
public class MillBlockEntity extends ManualMachineBlockEntity {
    public MillBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MILL.get(), pos, state);
    }

    @Override
    protected MachineKind kind() { return ModRecipes.MILLING; }

    @Override
    protected SoundEvent turnSound() { return SoundEvents.GRINDSTONE_USE; }
}
