package com.ageofindustry.guide;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Structure of the guide book. Every entry is a guide page about one item or mechanism; the entry is
 * "completed" when the player has obtained its item. Texts live in the language files:
 *   guide.ageofindustry.chapter.<chapter>                 chapter name
 *   entry.ageofindustry.<id>.title                        title (only for entries without an item)
 *   entry.ageofindustry.<id>.p1 .. pN                     paragraphs
 *   entry.ageofindustry.<id>.caption                      caption of the picture (if any)
 * Pictures are textures/gui/guide/<image>.png. Recipes under each item are read from the game's recipes.
 */
public final class GuideContent {
    public record Entry(String id, @Nullable String itemId, int paragraphs, @Nullable String image, int imgW, int imgH) {
        @Nullable
        public Item item() {
            if (itemId == null) return null;
            return BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(itemId)).orElse(null);
        }

        public boolean isQuest() { return itemId != null; }
    }

    public record Chapter(String id, List<Entry> entries) {}

    private static Entry intro(String chapter, int paragraphs, String image, int w, int h) {
        return new Entry(chapter + "_intro", null, paragraphs, image, w, h);
    }

    private static Entry e(String id, int paragraphs) {
        return new Entry(id, "ageofindustry:" + id, paragraphs, null, 0, 0);
    }

    private static Entry e(String id, int paragraphs, String image, int w, int h) {
        return new Entry(id, "ageofindustry:" + id, paragraphs, image, w, h);
    }

    public static final List<Chapter> CHAPTERS = List.of(
            new Chapter("primitive", List.of(
                    intro("primitive", 2, null, 0, 0),
                    e("hammer", 2),
                    e("iron_plate", 2),
                    e("copper_plate", 2),
                    e("mill", 3, "mill", 96, 110),
                    e("iron_dust", 2),
                    e("copper_dust", 2))),
            new Chapter("earlydawn", List.of(
                    intro("earlydawn", 3, null, 0, 0),
                    e("hand_press", 3),
                    e("gear", 2),
                    e("copper_wire", 2),
                    e("forge", 3),
                    e("steel_ingot", 2),
                    e("bronze_ingot", 2),
                    e("modular_table", 3),
                    e("module_core", 2),
                    e("module_wide_dig", 2),
                    e("module_tree_feller", 2),
                    e("module_night_vision", 2),
                    e("module_jump", 2),
                    e("module_shock_absorber", 2))),
            new Chapter("mechanical", List.of(
                    intro("mechanical", 3, "mech_setup", 200, 56),
                    e("machine_casing", 2),
                    e("shaft", 2),
                    e("gearbox", 2),
                    e("windmill", 3),
                    e("water_wheel", 2, "water_setup", 200, 56),
                    e("crusher", 3),
                    e("mechanical_press", 2),
                    e("modular_table_mk2", 2),
                    e("module_speed", 2),
                    e("module_aqua_lung", 2),
                    e("module_fire_ward", 2),
                    e("module_regeneration", 2))),
            new Chapter("hightech", List.of(
                    intro("hightech", 3, null, 0, 0),
                    e("mechanical_part", 2),
                    e("electrical_component", 2),
                    e("robot_part", 2),
                    e("collector_robot", 3),
                    e("mechanical_helper", 3),
                    e("modular_table_mk3", 2),
                    e("module_elytra", 2)))
    );

    /** All entries that have an item (they act as quests). */
    public static List<Entry> allQuests() {
        List<Entry> all = new ArrayList<>();
        for (Chapter c : CHAPTERS) for (Entry en : c.entries()) if (en.isQuest()) all.add(en);
        return all;
    }

    private GuideContent() {}
}
