package com.pexifey.pexlineclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

public class RenderUtil {

    private static final Minecraft mc = Minecraft.getMinecraft();

    public static void drawRect(double x, double y, double w, double h, int color) {
        double r = ((color >> 16) & 0xFF) / 255.0;
        double g = ((color >> 8) & 0xFF) / 255.0;
        double b = (color & 0xFF) / 255.0;
        double a = ((color >> 24) & 0xFF) / 255.0;

        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.color((float)r, (float)g, (float)b, (float)a);

        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2d(x, y);
        GL11.glVertex2d(x, y + h);
        GL11.glVertex2d(x + w, y + h);
        GL11.glVertex2d(x + w, y);
        GL11.glEnd();

        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void drawRoundedRect(double x, double y, double w, double h, double radius, int color) {
        drawRect(x + radius, y, w - radius * 2, h, color);
        drawRect(x, y + radius, radius, h - radius * 2, color);
        drawRect(x + w - radius, y + radius, radius, h - radius * 2, color);
        drawCircleQuadrant(x + radius, y + radius, radius, color, 2);
        drawCircleQuadrant(x + w - radius, y + radius, radius, color, 1);
        drawCircleQuadrant(x + radius, y + h - radius, radius, color, 3);
        drawCircleQuadrant(x + w - radius, y + h - radius, radius, color, 4);
    }

    private static void drawCircleQuadrant(double cx, double cy, double r, int color, int quadrant) {
        double ra = ((color >> 16) & 0xFF) / 255.0;
        double ga = ((color >> 8) & 0xFF) / 255.0;
        double ba = (color & 0xFF) / 255.0;
        double aa = ((color >> 24) & 0xFF) / 255.0;

        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.color((float)ra, (float)ga, (float)ba, (float)aa);

        double startAngle = (quadrant - 1) * 90.0;
        GL11.glBegin(GL11.GL_TRIANGLE_FAN);
        GL11.glVertex2d(cx, cy);
        for (int i = 0; i <= 10; i++) {
            double angle = Math.toRadians(startAngle + i * 9.0);
            GL11.glVertex2d(cx + Math.cos(angle) * r, cy - Math.sin(angle) * r);
        }
        GL11.glEnd();

        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void drawBorder(double x, double y, double w, double h, double thickness, int color) {
        drawRect(x, y, w, thickness, color);
        drawRect(x, y + h - thickness, w, thickness, color);
        drawRect(x, y, thickness, h, color);
        drawRect(x + w - thickness, y, thickness, h, color);
    }

    public static void drawGradientRect(double x, double y, double w, double h, int colorTop, int colorBottom) {
        double r1 = ((colorTop >> 16) & 0xFF) / 255.0, g1 = ((colorTop >> 8) & 0xFF) / 255.0,
               b1 = (colorTop & 0xFF) / 255.0, a1 = ((colorTop >> 24) & 0xFF) / 255.0;
        double r2 = ((colorBottom >> 16) & 0xFF) / 255.0, g2 = ((colorBottom >> 8) & 0xFF) / 255.0,
               b2 = (colorBottom & 0xFF) / 255.0, a2 = ((colorBottom >> 24) & 0xFF) / 255.0;

        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glShadeModel(GL11.GL_SMOOTH);

        GL11.glBegin(GL11.GL_QUADS);
        GL11.glColor4d(r1, g1, b1, a1); GL11.glVertex2d(x, y);
        GL11.glColor4d(r2, g2, b2, a2); GL11.glVertex2d(x, y + h);
        GL11.glColor4d(r2, g2, b2, a2); GL11.glVertex2d(x + w, y + h);
        GL11.glColor4d(r1, g1, b1, a1); GL11.glVertex2d(x + w, y);
        GL11.glEnd();

        GL11.glShadeModel(GL11.GL_FLAT);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void drawLine(double x1, double y1, double x2, double y2, float width, int color) {
        double r = ((color >> 16) & 0xFF) / 255.0;
        double g = ((color >> 8) & 0xFF) / 255.0;
        double b = (color & 0xFF) / 255.0;
        double a = ((color >> 24) & 0xFF) / 255.0;

        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GL11.glLineWidth(width);
        GlStateManager.color((float)r, (float)g, (float)b, (float)a);

        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex2d(x1, y1);
        GL11.glVertex2d(x2, y2);
        GL11.glEnd();

        GL11.glLineWidth(1.0f);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void drawCircle(double cx, double cy, double r, int segments, int color) {
        double ra = ((color >> 16) & 0xFF) / 255.0;
        double ga = ((color >> 8) & 0xFF) / 255.0;
        double ba = (color & 0xFF) / 255.0;
        double aa = ((color >> 24) & 0xFF) / 255.0;

        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.color((float)ra, (float)ga, (float)ba, (float)aa);

        GL11.glBegin(GL11.GL_TRIANGLE_FAN);
        GL11.glVertex2d(cx, cy);
        for (int i = 0; i <= segments; i++) {
            double angle = 2 * Math.PI * i / segments;
            GL11.glVertex2d(cx + Math.cos(angle) * r, cy + Math.sin(angle) * r);
        }
        GL11.glEnd();

        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void scissor(int x, int y, int w, int h) {
        Minecraft mc = Minecraft.getMinecraft();
        int scale = mc.gameSettings.guiScale;
        if (scale == 0) scale = 4;
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x * scale, mc.displayHeight - (y + h) * scale, w * scale, h * scale);
    }

    public static void scissorEnd() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }
}
