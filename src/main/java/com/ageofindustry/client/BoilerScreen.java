package com.ageofindustry.client;

import com.ageofindustry.AgeOfIndustry;
import com.ageofindustry.steam.SteamBoilerBlockEntity;
import com.ageofindustry.steam.SteamBoilerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class BoilerScreen extends AbstractContainerScreen<SteamBoilerMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AgeOfIndustry.MODID, "textures/gui/machine.png");

    // bar geometry relative to the GUI
    private static final int WATER_X = 48, STEAM_X = 114, BAR_Y = 16, BAR_W = 14, BAR_H = 50;
    private static final int FLAME_X = 81, FLAME_Y = 32, FLAME_W = 14, FLAME_H = 14;

    public BoilerScreen(SteamBoilerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    private void bar(GuiGraphics g, int x, int y, int w, int h, int value, int max, int color) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF373737);
        g.fill(x, y, x + w, y + h, 0xFF8B8B8B);
        int fill = max > 0 ? h * Math.min(value, max) / max : 0;
        if (fill > 0) g.fill(x, y + h - fill, x + w, y + h, color);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        for (Slot s : menu.slots) {
            g.blit(TEXTURE, leftPos + s.x - 1, topPos + s.y - 1, 176, 0, 18, 18);
        }
        bar(g, leftPos + WATER_X, topPos + BAR_Y, BAR_W, BAR_H, menu.water(), SteamBoilerBlockEntity.WATER_CAPACITY, 0xFF3F76E4);
        bar(g, leftPos + STEAM_X, topPos + BAR_Y, BAR_W, BAR_H, menu.steam(), SteamBoilerBlockEntity.STEAM_CAPACITY, 0xFFE8E8E8);
        bar(g, leftPos + FLAME_X, topPos + FLAME_Y, FLAME_W, FLAME_H, menu.burn(), menu.burnTotal(), 0xFFFF8A1F);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        if (isHover(mouseX, mouseY, WATER_X, BAR_Y, BAR_W, BAR_H)) {
            g.renderTooltip(font, Component.translatable("gui.ageofindustry.water",
                    menu.water(), SteamBoilerBlockEntity.WATER_CAPACITY), mouseX, mouseY);
        } else if (isHover(mouseX, mouseY, STEAM_X, BAR_Y, BAR_W, BAR_H)) {
            g.renderTooltip(font, Component.translatable("gui.ageofindustry.steam",
                    menu.steam(), SteamBoilerBlockEntity.STEAM_CAPACITY), mouseX, mouseY);
        }
    }

    private boolean isHover(int mx, int my, int x, int y, int w, int h) {
        return mx >= leftPos + x && mx < leftPos + x + w && my >= topPos + y && my < topPos + y + h;
    }
}
