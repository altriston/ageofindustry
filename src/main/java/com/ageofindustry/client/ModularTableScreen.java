package com.ageofindustry.client;

import com.ageofindustry.AgeOfIndustry;
import com.ageofindustry.modular.Modules;
import com.ageofindustry.modular.ModularTableMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class ModularTableScreen extends AbstractContainerScreen<ModularTableMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AgeOfIndustry.MODID, "textures/gui/machine.png");

    private final Button[] removeButtons = new Button[3];

    public ModularTableScreen(ModularTableMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = 1000; // hide the "Inventory" label, the buttons use that space
    }

    private void press(int id) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.translatable("gui.ageofindustry.table.install"), b -> press(0))
                .bounds(leftPos + 38, topPos + 60, 106, 18).build());
        for (int i = 0; i < 3; i++) {
            final int id = i + 1;
            removeButtons[i] = addRenderableWidget(Button.builder(Component.literal("x"), b -> press(id))
                    .bounds(leftPos + 140, topPos + 19 + i * 12, 14, 11).build());
        }
        updateRemoveButtons();
    }

    private List<String> installed() {
        ItemStack equip = menu.getSlot(0).getItem();
        return equip.isEmpty() ? List.of() : Modules.get(equip);
    }

    private void updateRemoveButtons() {
        int n = installed().size();
        for (int i = 0; i < 3; i++) {
            if (removeButtons[i] != null) removeButtons[i].visible = i < n;
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateRemoveButtons();
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        for (Slot s : menu.slots) {
            g.blit(TEXTURE, leftPos + s.x - 1, topPos + s.y - 1, 176, 0, 18, 18);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        List<String> mods = installed();
        if (menu.getSlot(0).getItem().isEmpty()) {
            g.drawString(font, Component.translatable("gui.ageofindustry.table.put_item"), 38, 22, 0x404040, false);
        } else if (mods.isEmpty()) {
            g.drawString(font, Component.translatable("gui.ageofindustry.table.none"), 38, 22, 0x404040, false);
        } else {
            for (int i = 0; i < mods.size() && i < 3; i++) {
                g.drawString(font, Component.translatable("item.ageofindustry.module_" + mods.get(i)), 38, 21 + i * 12, 0x2B2B2B, false);
            }
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
