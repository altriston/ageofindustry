package com.ageofindustry.client;

import com.ageofindustry.guide.ClientQuestData;
import com.ageofindustry.guide.GuideContent;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class GuideBookScreen extends Screen {
    private static final int W = 330, H = 200, LEFT_COL = 106, QUESTS_PER_PAGE = 4;
    private static final int TEXT = 0x2B1B0E, TEXT_DIM = 0x5A4630, TEXT_DONE = 0x1E7A1E;

    private int left, top;
    private int chapter = 0, page = 0;
    private boolean questsTab = false;

    public GuideBookScreen() {
        super(Component.translatable("item.ageofindustry.guide_book"));
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        List<GuideContent.Chapter> chapters = GuideContent.CHAPTERS;

        for (int i = 0; i < chapters.size(); i++) {
            final int idx = i;
            Button b = Button.builder(Component.translatable("guide.ageofindustry.chapter." + chapters.get(i).id()), btn -> {
                chapter = idx;
                page = 0;
                rebuildWidgets();
            }).bounds(left + 4, top + 26 + i * 24, LEFT_COL - 8, 20).build();
            b.active = i != chapter;
            addRenderableWidget(b);
        }

        Button guideTab = Button.builder(Component.translatable("gui.ageofindustry.guide.tab_guide"), btn -> {
            questsTab = false;
            page = 0;
            rebuildWidgets();
        }).bounds(left + LEFT_COL + 6, top + 6, 70, 16).build();
        guideTab.active = questsTab;
        addRenderableWidget(guideTab);

        Button questTab = Button.builder(Component.translatable("gui.ageofindustry.guide.tab_quests"), btn -> {
            questsTab = true;
            page = 0;
            rebuildWidgets();
        }).bounds(left + LEFT_COL + 80, top + 6, 70, 16).build();
        questTab.active = !questsTab;
        addRenderableWidget(questTab);

        int pages = pageCount();
        if (pages > 1) {
            Button prev = Button.builder(Component.literal("<"), btn -> {
                page--;
                rebuildWidgets();
            }).bounds(left + LEFT_COL + 6, top + H - 24, 24, 16).build();
            prev.active = page > 0;
            addRenderableWidget(prev);

            Button next = Button.builder(Component.literal(">"), btn -> {
                page++;
                rebuildWidgets();
            }).bounds(left + W - 30, top + H - 24, 24, 16).build();
            next.active = page < pages - 1;
            addRenderableWidget(next);
        }
    }

    private int pageCount() {
        GuideContent.Chapter ch = GuideContent.CHAPTERS.get(chapter);
        return questsTab ? Math.max(1, (ch.quests().size() + QUESTS_PER_PAGE - 1) / QUESTS_PER_PAGE) : ch.pages();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        g.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFF2B1B0E);
        g.fill(left, top, left + W, top + H, 0xFFD9C7A0);
        g.fill(left, top, left + LEFT_COL, top + H, 0xFFB89F6E);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawString(font, Component.literal("Age of Industry"), left + 8, top + 10, TEXT, false);

        GuideContent.Chapter ch = GuideContent.CHAPTERS.get(chapter);
        int x0 = left + LEFT_COL + 8;
        int contentWidth = W - LEFT_COL - 16;

        if (!questsTab) {
            Component text = Component.translatable("guide.ageofindustry." + ch.id() + "." + (page + 1));
            List<FormattedCharSequence> lines = font.split(text, contentWidth);
            for (int i = 0; i < lines.size(); i++) {
                g.drawString(font, lines.get(i), x0, top + 30 + i * 10, TEXT, false);
            }
        } else {
            int y = top + 28;
            List<GuideContent.Quest> all = ch.quests();
            int from = Math.min(page * QUESTS_PER_PAGE, all.size());
            int to = Math.min(from + QUESTS_PER_PAGE, all.size());
            for (GuideContent.Quest q : all.subList(from, to)) {
                Item item = q.item();
                if (item == null) continue;
                boolean done = ClientQuestData.has(q.id());
                g.renderItem(new ItemStack(item), x0, y + 4);
                Component title = Component.literal(done ? "[x] " : "[ ] ")
                        .append(Component.translatable("quest.ageofindustry." + q.id() + ".title"));
                g.drawString(font, title, x0 + 22, y, done ? TEXT_DONE : TEXT, false);
                List<FormattedCharSequence> desc = font.split(
                        Component.translatable("quest.ageofindustry." + q.id() + ".desc"), contentWidth - 22);
                for (int j = 0; j < desc.size() && j < 2; j++) {
                    g.drawString(font, desc.get(j), x0 + 22, y + 10 + j * 9, TEXT_DIM, false);
                }
                y += 36;
            }
            Component count = Component.translatable("gui.ageofindustry.guide.completed",
                    ClientQuestData.count(ch), ch.quests().size());
            g.drawString(font, count, x0 + 34, top + H - 20, TEXT, false);
        }
        if (pageCount() > 1) {
            Component indicator = Component.literal((page + 1) + "/" + pageCount());
            g.drawString(font, indicator, left + W - 34 - font.width(indicator), top + H - 20, TEXT_DIM, false);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
