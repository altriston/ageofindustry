package com.ageofindustry.robot;

import net.minecraft.world.inventory.MenuType;
import com.ageofindustry.registry.ModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Rolls after its owner and picks up dropped items into an 18-slot storage. */
public class CollectorRobotEntity extends RobotEntity {
    public CollectorRobotEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level, 18);
    }

    @Override
    protected void registerRobotGoals() {
        goalSelector.addGoal(2, new CollectItemsGoal(this));
    }

    @Override
    protected ItemStack pickupStack() {
        return new ItemStack(ModItems.COLLECTOR_ROBOT.get());
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inv) {
        return new ChestMenu(MenuType.GENERIC_9x2, id, inv, inventory, 2);
    }

    /** True if at least part of the stack fits into the storage. */
    public boolean canTake(ItemStack stack) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack s = inventory.getItem(i);
            if (s.isEmpty()) return true;
            if (ItemStack.isSameItemSameComponents(s, stack) && s.getCount() < s.getMaxStackSize()) return true;
        }
        return false;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && isAlive() && tickCount % 4 == 0) pickUp();
    }

    private void pickUp() {
        for (ItemEntity entity : level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(1.2, 0.5, 1.2),
                e -> e.isAlive() && !e.hasPickUpDelay())) {
            ItemStack rest = inventory.addItem(entity.getItem().copy());
            if (rest.isEmpty()) {
                entity.discard();
            } else {
                entity.setItem(rest);
            }
            level().playSound(null, blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.2f,
                    1.0f + (random.nextFloat() - random.nextFloat()) * 0.3f);
        }
    }
}
