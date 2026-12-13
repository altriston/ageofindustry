package com.ageofindustry.robot;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

/** Walks to the owner when he is farther than startDistance and teleports to him when he is very far. */
public class RobotFollowOwnerGoal extends Goal {
    private final RobotEntity robot;
    private final double speed;
    private final float startDistance;
    private final float stopDistance;
    private Player owner;
    private int recalc;

    public RobotFollowOwnerGoal(RobotEntity robot, double speed, float startDistance, float stopDistance) {
        this.robot = robot;
        this.speed = speed;
        this.startDistance = startDistance;
        this.stopDistance = stopDistance;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        Player p = robot.getOwner();
        if (p == null || p.isSpectator()) return false;
        if (robot.distanceToSqr(p) < startDistance * startDistance) return false;
        owner = p;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return owner != null && owner.isAlive() && robot.distanceToSqr(owner) > stopDistance * stopDistance;
    }

    @Override
    public void start() {
        recalc = 0;
    }

    @Override
    public void stop() {
        owner = null;
        robot.getNavigation().stop();
    }

    @Override
    public void tick() {
        robot.getLookControl().setLookAt(owner, 10.0f, robot.getMaxHeadXRot());
        if (--recalc > 0) return;
        recalc = 10;
        if (robot.distanceToSqr(owner) >= 24.0 * 24.0) {
            teleportToOwner();
        } else {
            robot.getNavigation().moveTo(owner, speed);
        }
    }

    private void teleportToOwner() {
        for (int i = 0; i < 12; i++) {
            double x = owner.getX() + robot.getRandom().nextInt(5) - 2;
            double z = owner.getZ() + robot.getRandom().nextInt(5) - 2;
            double y = owner.getY();
            if (robot.level().noCollision(robot, robot.getBoundingBox().move(x - robot.getX(), y - robot.getY(), z - robot.getZ()))) {
                robot.moveTo(x, y, z, robot.getYRot(), robot.getXRot());
                robot.getNavigation().stop();
                return;
            }
        }
    }
}
