package com.pexifey.pexlineclient.util;

import java.awt.Color;

public class ColorUtil {

    public static final int PRIMARY = 0xFFAA88FF;
    public static final int ACCENT  = 0xFFCC99FF;
    public static final int DARK    = 0xFF1A1A2E;
    public static final int BG      = 0xCC16213E;
    public static final int WHITE   = 0xFFFFFFFF;
    public static final int BLACK   = 0xFF000000;

    public static int rgba(int r, int g, int b, int a) {
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    public static int lerp(int colorA, int colorB, float t) {
        int ar = (colorA >> 16) & 0xFF, ag = (colorA >> 8) & 0xFF, ab = colorA & 0xFF, aa = (colorA >> 24) & 0xFF;
        int br = (colorB >> 16) & 0xFF, bg = (colorB >> 8) & 0xFF, bb = colorB & 0xFF, ba = (colorB >> 24) & 0xFF;
        int r = (int)(ar + (br - ar) * t);
        int g = (int)(ag + (bg - ag) * t);
        int b = (int)(ab + (bb - ab) * t);
        int a = (int)(aa + (ba - aa) * t);
        return rgba(r, g, b, a);
    }

    public static int rainbow(long offset) {
        float hue = (System.currentTimeMillis() + offset) % 5000L / 5000.0f;
        return Color.HSBtoRGB(hue, 0.7f, 1.0f) | 0xFF000000;
    }

    public static int purpleTheme(float brightness) {
        return rgba((int)(170 * brightness), (int)(136 * brightness), (int)(255 * brightness), 255);
    }
}
