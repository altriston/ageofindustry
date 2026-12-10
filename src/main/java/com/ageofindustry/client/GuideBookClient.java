package com.ageofindustry.client;

import net.minecraft.client.Minecraft;

public class GuideBookClient {
    public static void open() {
        Minecraft.getInstance().setScreen(new GuideBookScreen());
    }
}
