package com.ageofindustry.client;

import com.ageofindustry.AgeOfIndustry;
import com.ageofindustry.machine.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AgeOfIndustry.MODID, "textures/gui/machine.png");

    public MachineScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        for (Slot s : menu.slots) {
            g.blit(TEXTURE, leftPos + s.x - 1, topPos + s.y - 1, 176, 0, 18, 18);
        }
        g.blit(TEXTURE, leftPos + 84, topPos + 35, 176, 18, 24, 17);
        int w = menu.progress() * 24 / menu.maxProgress();
        if (w > 0) g.blit(TEXTURE, leftPos + 84, topPos + 35, 200, 18, w, 17);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        int supply = menu.supply(), demand = menu.demand();
        Component text;
        int color;
        if (supply <= 0) {
            text = Component.translatable("gui.ageofindustry.no_power");
            color = 0xB71C1C;
        } else {
            text = Component.translatable("gui.ageofindustry.power", supply, demand);
            color = supply >= demand ? 0x2E7D32 : 0xB71C1C;
        }
        g.drawString(font, text, 8, 58, color, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
