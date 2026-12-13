package com.ageofindustry.robot;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/** Drives to dropped items near the robot (and not too far from its owner). */
public class CollectItemsGoal extends Goal {
    private static final double RANGE = 8.0;
    private final CollectorRobotEntity robot;
    private ItemEntity target;
    private int recalc;

    public CollectItemsGoal(CollectorRobotEntity robot) {
        this.robot = robot;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    private ItemEntity findTarget() {
        Player owner = robot.getOwner();
        List<ItemEntity> items = robot.level().getEntitiesOfClass(ItemEntity.class,
                robot.getBoundingBox().inflate(RANGE, 2.0, RANGE),
                e -> e.isAlive() && robot.canTake(e.getItem())
                        && (owner == null || e.distanceToSqr(owner) < 20.0 * 20.0));
        return items.stream().min(Comparator.comparingDouble(robot::distanceToSqr)).orElse(null);
    }

    @Override
    public boolean canUse() {
        target = findTarget();
        return target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return target != null && target.isAlive() && robot.canTake(target.getItem()) && robot.distanceToSqr(target) < 14.0 * 14.0;
    }

    @Override
    public void start() {
        recalc = 0;
    }

    @Override
    public void stop() {
        target = null;
        robot.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (--recalc > 0) return;
        recalc = 8;
        robot.getNavigation().moveTo(target, 1.25);
    }
}
