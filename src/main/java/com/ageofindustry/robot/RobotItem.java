package com.ageofindustry.robot;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/** Item that places a robot on the ground; the placing player becomes its owner. */
public class RobotItem extends Item {
    private final Supplier<? extends EntityType<? extends RobotEntity>> type;

    public RobotItem(Properties properties, Supplier<? extends EntityType<? extends RobotEntity>> type) {
        super(properties);
        this.type = type;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (!(level instanceof ServerLevel)) return InteractionResult.SUCCESS;
        Player player = ctx.getPlayer();
        BlockPos pos = ctx.getClickedPos().relative(ctx.getClickedFace());
        RobotEntity robot = type.get().create(level);
        if (robot == null) return InteractionResult.FAIL;
        robot.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player != null ? player.getYRot() : 0.0f, 0.0f);
        if (player != null) robot.setOwner(player);
        level.addFreshEntity(robot);
        if (player == null || !player.getAbilities().instabuild) ctx.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }
}
