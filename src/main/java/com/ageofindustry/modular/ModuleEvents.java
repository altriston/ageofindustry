package com.ageofindustry.modular;

import com.ageofindustry.AgeOfIndustry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The effects of the modules. */
@EventBusSubscriber(modid = AgeOfIndustry.MODID)
public class ModuleEvents {
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final int MAX_TREE_BLOCKS = 256;
    private static boolean busy = false; // our own extra breaks must not trigger more extra breaks

    // ------------------------------------------------------------ armor effects
    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        Set<String> active = new HashSet<>();
        for (EquipmentSlot slot : ARMOR) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.getItem() instanceof ModularArmorItem) active.addAll(Modules.get(stack));
        }
        if (active.isEmpty()) return;
        if (active.contains("night_vision")) give(player, MobEffects.NIGHT_VISION, 260, 0);
        if (active.contains("aqua_lung")) give(player, MobEffects.WATER_BREATHING, 60, 0);
        if (active.contains("speed")) give(player, MobEffects.MOVEMENT_SPEED, 60, 0);
        if (active.contains("jump")) give(player, MobEffects.JUMP, 60, 1);
        if (active.contains("fire_ward")) give(player, MobEffects.FIRE_RESISTANCE, 60, 0);
        if (active.contains("regeneration")) give(player, MobEffects.REGENERATION, 60, 0);
    }

    private static void give(ServerPlayer player, Holder<MobEffect> effect, int duration, int amplifier) {
        player.addEffect(new MobEffectInstance(effect, duration, amplifier, true, false, true));
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        if (boots.getItem() instanceof ModularArmorItem && Modules.has(boots, "shock_absorber")) {
            event.setDamageMultiplier(0.0f);
        }
    }

    // ------------------------------------------------------------ tools
    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (busy) return;
        if (!(event.getPlayer() instanceof ServerPlayer player) || player.isShiftKeyDown()) return;
        ItemStack tool = player.getMainHandItem();
        ServerLevel level = player.serverLevel();
        BlockPos pos = event.getPos();

        if (tool.getItem() instanceof ModularPickaxeItem && Modules.has(tool, "wide_dig")) {
            wideDig(player, level, pos, tool);
        } else if (tool.getItem() instanceof ModularAxeItem && Modules.has(tool, "tree_feller")
                && event.getState().is(BlockTags.LOGS)) {
            fellTree(player, level, pos, tool);
        }
    }

    private static boolean toolHasDurability(ItemStack tool) {
        return tool.getMaxDamage() - tool.getDamageValue() > 1;
    }

    private static void breakExtra(ServerPlayer player, BlockPos pos) {
        busy = true;
        try {
            player.gameMode.destroyBlock(pos);
        } finally {
            busy = false;
        }
    }

    private static void wideDig(ServerPlayer player, ServerLevel level, BlockPos pos, ItemStack tool) {
        if (!toolHasDurability(tool)) return;
        Direction side = player.getDirection().getClockWise();
        BlockPos extra = pos.relative(side);
        BlockState state = level.getBlockState(extra);
        if (state.isAir() || state.getDestroySpeed(level, extra) < 0 || level.getBlockEntity(extra) != null) return;
        if (!tool.isCorrectToolForDrops(state)) return;
        breakExtra(player, extra);
    }

    private static void fellTree(ServerPlayer player, ServerLevel level, BlockPos origin, ItemStack tool) {
        Set<BlockPos> seen = new HashSet<>();
        List<BlockPos> logs = new ArrayList<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        seen.add(origin);
        queue.add(origin);
        while (!queue.isEmpty() && logs.size() < MAX_TREE_BLOCKS) {
            BlockPos cur = queue.poll();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) continue;
                        BlockPos n = cur.offset(dx, dy, dz);
                        if (!seen.add(n)) continue;
                        if (level.getBlockState(n).is(BlockTags.LOGS)) {
                            logs.add(n);
                            queue.add(n);
                        }
                    }
                }
            }
        }
        for (BlockPos p : logs) {
            if (!toolHasDurability(tool)) break;
            breakExtra(player, p);
        }
    }
}
