package com.ageofindustry.client;

import com.ageofindustry.AgeOfIndustry;
import com.ageofindustry.mill.MillMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class MillScreen extends AbstractContainerScreen<MillMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AgeOfIndustry.MODID, "textures/gui/machine.png");

    public MillScreen(MillMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.translatable("gui.ageofindustry.mill.turn"), btn -> {
            if (minecraft != null && minecraft.gameMode != null) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, MillMenu.BUTTON_TURN);
            }
        }).bounds(leftPos + 44, topPos + 56, 88, 14).build());
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        for (Slot s : menu.slots) {
            g.blit(TEXTURE, leftPos + s.x - 1, topPos + s.y - 1, 176, 0, 18, 18);
        }
        g.blit(TEXTURE, leftPos + 84, topPos + 35, 176, 18, 24, 17);
        int w = menu.turns() * 24 / menu.needed();
        if (w > 0) g.blit(TEXTURE, leftPos + 84, topPos + 35, 200, 18, w, 17);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        if (menu.turns() > 0) {
            g.drawString(font, Component.translatable("gui.ageofindustry.mill.progress", menu.turns(), menu.needed()),
                    8, 20, 0x404040, false);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
