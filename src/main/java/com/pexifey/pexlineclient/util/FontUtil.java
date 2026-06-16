package com.pexifey.pexlineclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

public class FontUtil {

    private static FontRenderer fr;

    public static void init() {
        fr = Minecraft.getMinecraft().fontRendererObj;
    }

    public static FontRenderer get() {
        if (fr == null) fr = Minecraft.getMinecraft().fontRendererObj;
        return fr;
    }

    public static void drawString(String text, float x, float y, int color) {
        get().drawString(text, (int) x, (int) y, color);
    }

    public static void drawStringWithShadow(String text, float x, float y, int color) {
        get().drawStringWithShadow(text, x, (int) y, color);
    }

    public static void drawCenteredString(String text, float x, float y, int color) {
        get().drawString(text, (int)(x - get().getStringWidth(text) / 2f), (int) y, color);
    }

    public static int getStringWidth(String text) {
        return get().getStringWidth(text);
    }

    public static int getFontHeight() {
        return get().FONT_HEIGHT;
    }
}
