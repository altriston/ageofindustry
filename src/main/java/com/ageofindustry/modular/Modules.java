package com.ageofindustry.modular;

import com.ageofindustry.registry.ModComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** All module types and helpers to read the modules of an item stack. */
public final class Modules {
    public record Type(String id, EnumSet<Equipment.Kind> kinds) {}

    public static final Map<String, Type> TYPES = new LinkedHashMap<>();

    private static void add(String id, Equipment.Kind... kinds) {
        TYPES.put(id, new Type(id, EnumSet.copyOf(Arrays.asList(kinds))));
    }

    static {
        add("wide_dig", Equipment.Kind.PICKAXE);
        add("tree_feller", Equipment.Kind.AXE);
        add("night_vision", Equipment.Kind.HELMET);
        add("aqua_lung", Equipment.Kind.HELMET);
        add("speed", Equipment.Kind.LEGS);
        add("jump", Equipment.Kind.BOOTS);
        add("shock_absorber", Equipment.Kind.BOOTS);
        add("elytra", Equipment.Kind.CHEST);
        add("fire_ward", Equipment.Kind.HELMET, Equipment.Kind.CHEST, Equipment.Kind.LEGS, Equipment.Kind.BOOTS);
        add("regeneration", Equipment.Kind.HELMET, Equipment.Kind.CHEST, Equipment.Kind.LEGS, Equipment.Kind.BOOTS);
    }

    public static List<String> get(ItemStack stack) {
        return stack.getOrDefault(ModComponents.MODULES.get(), List.of());
    }

    public static boolean has(ItemStack stack, String id) {
        return get(stack).contains(id);
    }

    public static void appendTooltip(ItemStack stack, List<Component> tooltip, int maxSlots) {
        List<String> mods = get(stack);
        tooltip.add(Component.translatable("modular.ageofindustry.modules", mods.size(), maxSlots).withStyle(ChatFormatting.AQUA));
        for (String id : mods) {
            tooltip.add(Component.literal("- ").append(Component.translatable("item.ageofindustry.module_" + id))
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    private Modules() {}
}
