package com.ageofindustry.guide;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Structure of the guide book. All texts live in the language files:
 *  guide.ageofindustry.chapter.<chapter>             chapter title
 *  guide.ageofindustry.<chapter>.<n>                 guide page n (1..pages)
 *  quest.ageofindustry.<quest>.title / .desc         quest texts
 * A quest is completed once the player has had its item in the inventory (or crafted/smelted it).
 */
public final class GuideContent {
    public record Quest(String id, String itemId) {
        @Nullable
        public Item item() {
            return BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(itemId)).orElse(null);
        }
    }

    public record Chapter(String id, int pages, List<Quest> quests) {}

    private static Quest q(String id) {
        return new Quest(id, "ageofindustry:" + id);
    }

    public static final List<Chapter> CHAPTERS = List.of(
            new Chapter("primitive", 2, List.of(q("iron_plate"), q("gear"), q("machine_casing"), q("crusher"))),
            new Chapter("mechanical", 3, List.of(q("shaft"), q("gearbox"), q("windmill"), q("water_wheel"),
                    q("iron_dust"), q("mechanical_press"), q("copper_wire"), q("alloy_furnace"))),
            new Chapter("steam", 3, List.of(q("steam_boiler"), q("steam_pipe"), q("steam_engine"),
                    q("steel_ingot"), q("bronze_ingot"), q("industrial_grinder"), q("assembler"))),
            new Chapter("electrical", 2, List.of(q("mechanical_part"), q("electrical_component"), q("robot_part"), q("mount_part")))
    );

    public static List<Quest> allQuests() {
        List<Quest> all = new ArrayList<>();
        for (Chapter c : CHAPTERS) all.addAll(c.quests());
        return all;
    }

    private GuideContent() {}
}
