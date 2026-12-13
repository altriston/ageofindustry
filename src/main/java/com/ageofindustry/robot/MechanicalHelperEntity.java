package com.ageofindustry.robot;

import com.ageofindustry.registry.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.inventory.MenuType;

/** Walks after its owner and carries his things in a 9-slot backpack. */
public class MechanicalHelperEntity extends RobotEntity {
    public MechanicalHelperEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level, 9);
    }

    @Override
    protected ItemStack pickupStack() {
        return new ItemStack(ModItems.MECHANICAL_HELPER.get());
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inv) {
        return new ChestMenu(MenuType.GENERIC_9x1, id, inv, inventory, 1);
    }
}
