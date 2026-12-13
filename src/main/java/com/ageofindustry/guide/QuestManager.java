package com.ageofindustry.guide;

import com.ageofindustry.network.QuestSyncPayload;
import com.ageofindustry.registry.ModAttachments;
import com.ageofindustry.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Set;

public final class QuestManager {
    private static final String BOOK_MARKER = "_book";

    public static Set<String> data(ServerPlayer player) {
        return player.getData(ModAttachments.QUESTS);
    }

    public static void sync(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new QuestSyncPayload(new ArrayList<>(data(player))));
    }

    /** First join: give the guide book once. */
    public static void onLogin(ServerPlayer player) {
        Set<String> d = data(player);
        if (d.add(BOOK_MARKER)) {
            ItemStack book = new ItemStack(ModItems.GUIDE_BOOK.get());
            if (!player.getInventory().add(book)) player.drop(book, false);
        }
        sync(player);
    }

    /** Checks the whole inventory (called about once per second). */
    public static void checkInventory(ServerPlayer player) {
        Set<String> done = data(player);
        boolean changed = false;
        for (GuideContent.Entry q : GuideContent.allQuests()) {
            if (done.contains(q.id())) continue;
            Item item = q.item();
            if (item != null && hasItem(player, item)) {
                complete(player, q);
                changed = true;
            }
        }
        if (changed) sync(player);
    }

    /** Immediate check for an item the player just crafted or smelted. */
    public static void checkStack(ServerPlayer player, ItemStack stack) {
        Set<String> done = data(player);
        boolean changed = false;
        for (GuideContent.Entry q : GuideContent.allQuests()) {
            if (done.contains(q.id())) continue;
            Item item = q.item();
            if (item != null && stack.is(item)) {
                complete(player, q);
                changed = true;
            }
        }
        if (changed) sync(player);
    }

    private static boolean hasItem(ServerPlayer player, Item item) {
        for (ItemStack s : player.getInventory().items) if (s.is(item)) return true;
        for (ItemStack s : player.getInventory().offhand) if (s.is(item)) return true;
        return false;
    }

    private static void complete(ServerPlayer player, GuideContent.Entry q) {
        data(player).add(q.id());
        Item item = q.item();
        Component name = item == null ? Component.literal(q.id()) : new ItemStack(item).getHoverName();
        player.sendSystemMessage(Component.translatable("quest.ageofindustry.complete", name));
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, 1.2f);
    }

    private QuestManager() {}
}
