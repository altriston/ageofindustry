package com.ageofindustry.client;

import com.ageofindustry.AgeOfIndustry;
import com.ageofindustry.guide.ClientQuestData;
import com.ageofindustry.guide.GuideContent;
import com.ageofindustry.recipe.MachineKind;
import com.ageofindustry.recipe.MachineRecipe;
import com.ageofindustry.registry.ModItems;
import com.ageofindustry.registry.ModRecipes;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.ArrayList;
import java.util.List;

/**
 * Guide book: chapter tabs on top, list of entries on the left, selected entry on the right.
 * An entry shows its text, the real recipes of its item (read from the game) and an optional picture.
 */
public class GuideBookScreen extends Screen {
    private static final int W = 400, H = 236, LIST_W = 112;
    private static final int TEXT = 0x2B1B0E, DIM = 0x5A4630, DONE = 0x1E7A1E;
    private static final int MAX_RECIPES_PER_KIND = 2, MAX_RECIPES = 5;

    private int left, top;
    private static final int VISIBLE_ENTRIES = 11;
    private int chapter = 0, entryIdx = 0, listScroll = 0;
    private double scroll = 0;
    private int contentHeight = 0;
    private List<Block> blocks = List.of();
    private ItemStack hovered = ItemStack.EMPTY;

    public GuideBookScreen() {
        super(Component.translatable("item.ageofindustry.guide_book"));
    }

    // ------------------------------------------------------------------ layout
    private int areaX() { return left + LIST_W + 8; }
    private int areaW() { return W - LIST_W - 16; }
    private int areaY() { return top + 52; }
    private int areaH() { return H - 60; }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        List<GuideContent.Chapter> chapters = GuideContent.CHAPTERS;

        int tabW = (W - 8) / chapters.size();
        for (int i = 0; i < chapters.size(); i++) {
            final int idx = i;
            Button b = Button.builder(Component.translatable("guide.ageofindustry.chapter." + chapters.get(i).id()), btn -> {
                chapter = idx;
                entryIdx = 0;
                listScroll = 0;
                scroll = 0;
                rebuildWidgets();
            }).bounds(left + 4 + i * tabW, top + 4, tabW - 2, 18).build();
            b.active = i != chapter;
            addRenderableWidget(b);
        }

        List<GuideContent.Entry> entries = GuideContent.CHAPTERS.get(chapter).entries();
        int firstVisible = Math.max(0, Math.min(listScroll, entries.size() - VISIBLE_ENTRIES));
        listScroll = firstVisible;
        for (int j = firstVisible; j < entries.size() && j < firstVisible + VISIBLE_ENTRIES; j++) {
            final int idx = j;
            GuideContent.Entry en = entries.get(j);
            Component label = entryTitle(en);
            if (en.isQuest()) {
                label = (ClientQuestData.has(en.id())
                        ? Component.literal("\u2714 ").withStyle(ChatFormatting.GREEN)
                        : Component.literal("   ")).append(label);
            }
            Button b = Button.builder(label, btn -> {
                entryIdx = idx;
                scroll = 0;
                rebuildWidgets();
            }).bounds(left + 4, top + 28 + (j - firstVisible) * 17, LIST_W - 8, 16).build();
            b.active = j != entryIdx;
            addRenderableWidget(b);
        }
        buildContent();
    }

    private Component entryTitle(GuideContent.Entry en) {
        Item item = en.item();
        if (item != null) return new ItemStack(item).getHoverName();
        return Component.translatable("entry.ageofindustry." + en.id() + ".title");
    }

    // ------------------------------------------------------------------ content blocks
    private interface Block {
        int height();

        void render(GuiGraphics g, int x, int y, int mx, int my, int clipTop, int clipBottom);
    }

    private void buildContent() {
        List<GuideContent.Entry> entries = GuideContent.CHAPTERS.get(chapter).entries();
        if (entryIdx >= entries.size()) entryIdx = 0;
        GuideContent.Entry en = entries.get(entryIdx);
        int w = areaW() - 8;
        List<Block> list = new ArrayList<>();

        for (int p = 1; p <= en.paragraphs(); p++) {
            list.add(new TextBlock(font.split(Component.translatable("entry.ageofindustry." + en.id() + ".p" + p), w), TEXT));
            if (p == 1 && en.item() != null) list.addAll(recipeBlocks(en.item()));
        }
        if (en.image() != null) {
            ResourceLocation tex = ResourceLocation.fromNamespaceAndPath(AgeOfIndustry.MODID, "textures/gui/guide/" + en.image() + ".png");
            list.add(new ImageBlock(tex, en.imgW(), en.imgH(),
                    font.split(Component.translatable("entry.ageofindustry." + en.id() + ".caption"), w)));
        }
        blocks = list;
        int h = 0;
        for (Block b : list) h += b.height();
        contentHeight = h;
    }

    private class TextBlock implements Block {
        private final List<FormattedCharSequence> lines;
        private final int color;

        TextBlock(List<FormattedCharSequence> lines, int color) {
            this.lines = lines;
            this.color = color;
        }

        @Override public int height() { return lines.size() * 10 + 6; }

        @Override
        public void render(GuiGraphics g, int x, int y, int mx, int my, int clipTop, int clipBottom) {
            for (int i = 0; i < lines.size(); i++) {
                int ly = y + i * 10;
                if (ly + 10 < clipTop || ly > clipBottom) continue;
                g.drawString(font, lines.get(i), x, ly, color, false);
            }
        }
    }

    private class ImageBlock implements Block {
        private final ResourceLocation tex;
        private final int w, h;
        private final List<FormattedCharSequence> caption;

        ImageBlock(ResourceLocation tex, int w, int h, List<FormattedCharSequence> caption) {
            this.tex = tex;
            this.w = w;
            this.h = h;
            this.caption = caption;
        }

        @Override public int height() { return h + 6 + caption.size() * 10 + 8; }

        @Override
        public void render(GuiGraphics g, int x, int y, int mx, int my, int clipTop, int clipBottom) {
            g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF2B1B0E);
            g.blit(tex, x, y, 0, 0, w, h, w, h);
            for (int i = 0; i < caption.size(); i++) {
                g.drawString(font, caption.get(i), x, y + h + 6 + i * 10, DIM, false);
            }
        }
    }

    // ------------------------------------------------------------------ recipes
    private static ItemStack pick(ItemStack[] options) {
        if (options.length == 0) return ItemStack.EMPTY;
        int tick = (int) (Util.getMillis() / 1000L);
        return options[tick % options.length];
    }

    private void slot(GuiGraphics g, int x, int y, ItemStack stack, int mx, int my, int clipTop, int clipBottom) {
        g.fill(x, y, x + 18, y + 18, 0xFF555555);
        g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
        if (stack.isEmpty()) return;
        g.renderItem(stack, x + 1, y + 1);
        g.renderItemDecorations(font, stack, x + 1, y + 1);
        if (mx >= x && mx < x + 18 && my >= y && my < y + 18 && my >= clipTop && my < clipBottom) hovered = stack;
    }

    private class CraftingBlock implements Block {
        private final List<Ingredient> grid;   // always 9 entries, may be empty ingredients
        private final ItemStack result;

        CraftingBlock(List<Ingredient> grid, ItemStack result) {
            this.grid = grid;
            this.result = result;
        }

        @Override public int height() { return 12 + 54 + 8; }

        @Override
        public void render(GuiGraphics g, int x, int y, int mx, int my, int clipTop, int clipBottom) {
            g.drawString(font, Component.translatable("gui.ageofindustry.guide.crafting"), x, y, DIM, false);
            int gy = y + 12;
            for (int i = 0; i < 9; i++) {
                Ingredient ing = grid.get(i);
                ItemStack s = ing.isEmpty() ? ItemStack.EMPTY : pick(ing.getItems());
                slot(g, x + (i % 3) * 18, gy + (i / 3) * 18, s, mx, my, clipTop, clipBottom);
            }
            g.drawString(font, "\u2192", x + 64, gy + 22, TEXT, false);
            slot(g, x + 80, gy + 18, result, mx, my, clipTop, clipBottom);
        }
    }

    private class MachineBlockView implements Block {
        private final String kindName;
        private final List<SizedIngredient> inputs;
        private final ItemStack result;
        private final int time;

        MachineBlockView(String kindName, List<SizedIngredient> inputs, ItemStack result, int time) {
            this.kindName = kindName;
            this.inputs = inputs;
            this.result = result;
            this.time = time;
        }

        @Override public int height() { return 12 + 18 + 12 + 8; }

        @Override
        public void render(GuiGraphics g, int x, int y, int mx, int my, int clipTop, int clipBottom) {
            Component machine = Component.translatable("block.ageofindustry." + machineBlock(kindName));
            if (kindName.equals("pressing")) {
                machine = Component.translatable("block.ageofindustry.hand_press").append(" / ").append(machine);
            }
            g.drawString(font, Component.translatable("gui.ageofindustry.guide.made_in", machine), x, y, DIM, false);
            int sy = y + 12;
            for (int i = 0; i < inputs.size(); i++) {
                SizedIngredient si = inputs.get(i);
                ItemStack s = pick(si.ingredient().getItems());
                if (!s.isEmpty()) s = s.copyWithCount(si.count());
                slot(g, x + i * 18, sy, s, mx, my, clipTop, clipBottom);
            }
            int ax = x + inputs.size() * 18 + 6;
            g.drawString(font, "\u2192", ax, sy + 5, TEXT, false);
            slot(g, ax + 16, sy, result, mx, my, clipTop, clipBottom);
            Component t = kindName.equals("milling")
                    ? Component.translatable("gui.ageofindustry.guide.turns", time)
                    : Component.translatable("gui.ageofindustry.guide.time", String.format("%.1f", time / 20.0));
            g.drawString(font, t, ax + 40, sy + 5, DIM, false);
        }
    }

    private static String machineBlock(String kindName) {
        return switch (kindName) {
            case "milling" -> "mill";
            case "crushing" -> "crusher";
            case "pressing" -> "mechanical_press";
            default -> "forge";
        };
    }

    private List<Block> recipeBlocks(Item item) {
        List<Block> out = new ArrayList<>();
        Level level = Minecraft.getInstance().level;
        if (level == null) return out;
        RecipeManager rm = level.getRecipeManager();
        var access = level.registryAccess();
        int count = 0;

        for (RecipeHolder<CraftingRecipe> h : rm.getAllRecipesFor(RecipeType.CRAFTING)) {
            if (count >= MAX_RECIPES) break;
            CraftingRecipe r = h.value();
            ItemStack result = r.getResultItem(access);
            if (!result.is(item)) continue;
            List<Ingredient> grid = new ArrayList<>(9);
            for (int i = 0; i < 9; i++) grid.add(Ingredient.EMPTY);
            List<Ingredient> ings = r.getIngredients();
            if (r instanceof ShapedRecipe sr) {
                for (int i = 0; i < ings.size(); i++) {
                    int cx = i % sr.getWidth(), cy = i / sr.getWidth();
                    if (cx < 3 && cy < 3) grid.set(cx + cy * 3, ings.get(i));
                }
            } else {
                for (int i = 0; i < ings.size() && i < 9; i++) grid.set(i, ings.get(i));
            }
            out.add(new CraftingBlock(grid, result));
            count++;
        }

        for (MachineKind kind : ModRecipes.ALL) {
            int perKind = 0;
            for (RecipeHolder<MachineRecipe> h : rm.getAllRecipesFor(kind.type.get())) {
                if (count >= MAX_RECIPES || perKind >= MAX_RECIPES_PER_KIND) break;
                MachineRecipe r = h.value();
                if (!r.result().is(item)) continue;
                out.add(new MachineBlockView(kind.name, r.inputs(), r.result(), r.time()));
                perKind++;
                count++;
            }
        }
        return out;
    }

    // ------------------------------------------------------------------ rendering
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        g.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFF2B1B0E);
        g.fill(left, top, left + W, top + H, 0xFFD9C7A0);
        g.fill(left, top + 26, left + LIST_W, top + H, 0xFFB89F6E);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        hovered = ItemStack.EMPTY;
        super.render(g, mouseX, mouseY, partialTick);

        GuideContent.Chapter ch = GuideContent.CHAPTERS.get(chapter);
        GuideContent.Entry en = ch.entries().get(entryIdx);
        int x0 = areaX();

        // chapter progress under the list
        g.drawString(font, Component.translatable("gui.ageofindustry.guide.completed",
                ClientQuestData.count(ch), ClientQuestData.total(ch)), left + 8, top + H - 14, TEXT, false);

        // entry list scrollbar
        int total = ch.entries().size();
        if (total > VISIBLE_ENTRIES) {
            int trackH = VISIBLE_ENTRIES * 17;
            int barH = Math.max(10, trackH * VISIBLE_ENTRIES / total);
            int barY = top + 28 + (trackH - barH) * listScroll / (total - VISIBLE_ENTRIES);
            g.fill(left + LIST_W - 3, top + 28, left + LIST_W - 1, top + 28 + trackH, 0x33000000);
            g.fill(left + LIST_W - 3, barY, left + LIST_W - 1, barY + barH, 0xFF5A4630);
        }

        // title row
        Item item = en.item();
        ItemStack icon = item != null ? new ItemStack(item) : new ItemStack(ModItems.GUIDE_BOOK.get());
        g.renderItem(icon, x0, top + 28);
        g.drawString(font, entryTitle(en), x0 + 22, top + 28, TEXT, false);
        if (en.isQuest()) {
            boolean done = ClientQuestData.has(en.id());
            g.drawString(font, Component.translatable(done ? "gui.ageofindustry.guide.done" : "gui.ageofindustry.guide.todo"),
                    x0 + 22, top + 39, done ? DONE : DIM, false);
        }

        // scrollable content
        int y1 = areaY(), hc = areaH();
        g.enableScissor(x0, y1, x0 + areaW(), y1 + hc);
        int y = (int) (y1 - scroll);
        for (Block b : blocks) {
            b.render(g, x0, y, mouseX, mouseY, y1, y1 + hc);
            y += b.height();
        }
        g.disableScissor();

        // scrollbar
        int max = Math.max(0, contentHeight - hc);
        if (max > 0) {
            int barX = x0 + areaW() - 3;
            g.fill(barX, y1, barX + 3, y1 + hc, 0x33000000);
            int barH = Math.max(12, hc * hc / contentHeight);
            int barY = y1 + (int) ((hc - barH) * (scroll / max));
            g.fill(barX, barY, barX + 3, barY + barH, 0xFF5A4630);
        }

        if (!hovered.isEmpty()) g.renderTooltip(font, hovered, mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (mouseX < left + LIST_W && mouseY > top + 26) {
            int total = GuideContent.CHAPTERS.get(chapter).entries().size();
            int maxScroll = Math.max(0, total - VISIBLE_ENTRIES);
            int next = Math.max(0, Math.min(maxScroll, listScroll - (int) Math.signum(scrollY)));
            if (next != listScroll) {
                listScroll = next;
                rebuildWidgets();
            }
            return true;
        }
        int max = Math.max(0, contentHeight - areaH());
        scroll = Math.max(0, Math.min(max, scroll - scrollY * 14));
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
