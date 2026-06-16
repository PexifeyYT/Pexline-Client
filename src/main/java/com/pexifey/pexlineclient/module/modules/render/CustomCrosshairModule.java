package com.pexifey.pexlineclient.module.modules.render;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.settings.ColorSetting;
import com.pexifey.pexlineclient.settings.ModeSetting;
import com.pexifey.pexlineclient.settings.SliderSetting;
import com.pexifey.pexlineclient.util.ColorUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class CustomCrosshairModule extends Module {

    private final ModeSetting    preset       = new ModeSetting  ("Preset",        "Crosshair style",          new String[]{"Cross","Dot","Circle","Square","Arrow","Plus","X","Custom"}, 0);
    private final SliderSetting  size         = new SliderSetting ("Size",          "Crosshair size",           8,  1,  30, 1);
    private final SliderSetting  thickness    = new SliderSetting ("Thickness",     "Line thickness",           2,  1,  5,  1);
    private final SliderSetting  gap          = new SliderSetting ("Gap",           "Center gap",               2,  0,  15, 1);
    private final ColorSetting   color        = new ColorSetting  ("Color",         "Crosshair color",          255,255,255,255);
    private final ColorSetting   outlineColor = new ColorSetting  ("Outline Color", "Outline color",            0,  0,  0,  200);
    private final BooleanSetting showOutline  = new BooleanSetting("Show Outline",  "Show crosshair outline",   true);
    private final BooleanSetting rainbowMode  = new BooleanSetting("Rainbow Mode",  "Rainbow animated color",   false);

    public CustomCrosshairModule() {
        super("Custom Crosshair", "Replaces the vanilla crosshair", Category.RENDER, false);
        addSetting(preset);
        addSetting(size);
        addSetting(thickness);
        addSetting(gap);
        addSetting(color);
        addSetting(outlineColor);
        addSetting(showOutline);
        addSetting(rainbowMode);
    }

    @Override
    public void onEnable() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onRenderOverlayPre(RenderGameOverlayEvent.Pre event) {
        if (event.type == RenderGameOverlayEvent.ElementType.CROSSHAIRS) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRenderOverlayPost(RenderGameOverlayEvent.Post event) {
        if (event.type == RenderGameOverlayEvent.ElementType.CROSSHAIRS) {
            drawCrosshair(event.resolution);
        }
    }

    private void drawCrosshair(ScaledResolution res) {
        int cx = res.getScaledWidth()  / 2;
        int cy = res.getScaledHeight() / 2;

        int s   = (int) size.getValue();
        int t   = (int) thickness.getValue();
        int g   = (int) gap.getValue();

        int drawColor = rainbowMode.getValue()
            ? ColorUtil.rainbow(0)
            : color.getRGB();

        int outCol = outlineColor.getRGB();

        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableTexture2D();

        switch (preset.getIndex()) {
            case 0: // Cross
                drawCross(cx, cy, s, t, g, drawColor, outCol);
                break;
            case 1: // Dot
                drawDot(cx, cy, t + 2, drawColor, outCol);
                break;
            case 2: // Circle
                drawCircleOutline(cx, cy, s, t, drawColor, outCol);
                break;
            case 3: // Square
                drawSquare(cx, cy, s, t, drawColor, outCol);
                break;
            case 4: // Arrow
                drawArrow(cx, cy, s, t, drawColor, outCol);
                break;
            case 5: // Plus (no gap)
                drawCross(cx, cy, s, t, 0, drawColor, outCol);
                break;
            case 6: // X
                drawX(cx, cy, s, t, drawColor, outCol);
                break;
            default: // Custom -> Cross
                drawCross(cx, cy, s, t, g, drawColor, outCol);
                break;
        }

        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    private void drawCross(int cx, int cy, int s, int t, int g, int col, int outCol) {
        // Horizontal left arm
        if (showOutline.getValue()) {
            RenderUtil.drawRect(cx - s - 1, cy - t / 2 - 1, s - g + 1, t + 2, outCol);
            // Horizontal right arm
            RenderUtil.drawRect(cx + g,     cy - t / 2 - 1, s - g + 1, t + 2, outCol);
            // Vertical top arm
            RenderUtil.drawRect(cx - t / 2 - 1, cy - s - 1, t + 2, s - g + 1, outCol);
            // Vertical bottom arm
            RenderUtil.drawRect(cx - t / 2 - 1, cy + g,     t + 2, s - g + 1, outCol);
        }
        RenderUtil.drawRect(cx - s, cy - t / 2, s - g, t, col);
        RenderUtil.drawRect(cx + g + 1, cy - t / 2, s - g, t, col);
        RenderUtil.drawRect(cx - t / 2, cy - s, t, s - g, col);
        RenderUtil.drawRect(cx - t / 2, cy + g + 1, t, s - g, col);
    }

    private void drawDot(int cx, int cy, int r, int col, int outCol) {
        if (showOutline.getValue()) {
            RenderUtil.drawCircle(cx, cy, r + 1, 16, outCol);
        }
        RenderUtil.drawCircle(cx, cy, r, 16, col);
    }

    private void drawCircleOutline(int cx, int cy, int r, int t, int col, int outCol) {
        if (showOutline.getValue()) {
            drawRing(cx, cy, r + 1, t + 2, outCol);
        }
        drawRing(cx, cy, r, t, col);
    }

    private void drawRing(int cx, int cy, int r, int t, int col) {
        int segments = 32;
        double ra = ((col >> 16) & 0xFF) / 255.0;
        double ga = ((col >> 8)  & 0xFF) / 255.0;
        double ba = (col & 0xFF) / 255.0;
        double aa = ((col >> 24) & 0xFF) / 255.0;

        GlStateManager.color((float)ra, (float)ga, (float)ba, (float)aa);
        GL11.glLineWidth(t);
        GL11.glBegin(GL11.GL_LINE_LOOP);
        for (int i = 0; i < segments; i++) {
            double angle = 2 * Math.PI * i / segments;
            GL11.glVertex2d(cx + Math.cos(angle) * r, cy + Math.sin(angle) * r);
        }
        GL11.glEnd();
        GL11.glLineWidth(1.0f);
    }

    private void drawSquare(int cx, int cy, int s, int t, int col, int outCol) {
        if (showOutline.getValue()) {
            RenderUtil.drawBorder(cx - s - 1, cy - s - 1, s * 2 + 2, s * 2 + 2, t + 2, outCol);
        }
        RenderUtil.drawBorder(cx - s, cy - s, s * 2, s * 2, t, col);
    }

    private void drawArrow(int cx, int cy, int s, int t, int col, int outCol) {
        // Up-pointing arrow
        double ra = ((col >> 16) & 0xFF) / 255.0;
        double ga = ((col >> 8)  & 0xFF) / 255.0;
        double ba = (col & 0xFF) / 255.0;
        double aa = ((col >> 24) & 0xFF) / 255.0;

        if (showOutline.getValue()) {
            double rao = ((outCol >> 16) & 0xFF) / 255.0;
            double gao = ((outCol >> 8)  & 0xFF) / 255.0;
            double bao = (outCol & 0xFF) / 255.0;
            double aao = ((outCol >> 24) & 0xFF) / 255.0;
            GL11.glLineWidth(t + 2);
            GlStateManager.color((float)rao,(float)gao,(float)bao,(float)aao);
            GL11.glBegin(GL11.GL_LINE_LOOP);
            GL11.glVertex2d(cx, cy - s);
            GL11.glVertex2d(cx - s, cy + s);
            GL11.glVertex2d(cx, cy + s / 2);
            GL11.glVertex2d(cx + s, cy + s);
            GL11.glEnd();
        }

        GlStateManager.color((float)ra, (float)ga, (float)ba, (float)aa);
        GL11.glLineWidth(t);
        GL11.glBegin(GL11.GL_LINE_LOOP);
        GL11.glVertex2d(cx, cy - s);
        GL11.glVertex2d(cx - s, cy + s);
        GL11.glVertex2d(cx, cy + s / 2);
        GL11.glVertex2d(cx + s, cy + s);
        GL11.glEnd();
        GL11.glLineWidth(1.0f);
    }

    private void drawX(int cx, int cy, int s, int t, int col, int outCol) {
        if (showOutline.getValue()) {
            GL11.glLineWidth(t + 2);
            double rao = ((outCol >> 16) & 0xFF) / 255.0;
            double gao = ((outCol >> 8)  & 0xFF) / 255.0;
            double bao = (outCol & 0xFF) / 255.0;
            double aao = ((outCol >> 24) & 0xFF) / 255.0;
            GlStateManager.color((float)rao,(float)gao,(float)bao,(float)aao);
            GL11.glBegin(GL11.GL_LINES);
            GL11.glVertex2d(cx - s, cy - s); GL11.glVertex2d(cx + s, cy + s);
            GL11.glVertex2d(cx + s, cy - s); GL11.glVertex2d(cx - s, cy + s);
            GL11.glEnd();
        }

        double ra = ((col >> 16) & 0xFF) / 255.0;
        double ga = ((col >> 8)  & 0xFF) / 255.0;
        double ba = (col & 0xFF) / 255.0;
        double aa = ((col >> 24) & 0xFF) / 255.0;
        GL11.glLineWidth(t);
        GlStateManager.color((float)ra,(float)ga,(float)ba,(float)aa);
        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex2d(cx - s, cy - s); GL11.glVertex2d(cx + s, cy + s);
        GL11.glVertex2d(cx + s, cy - s); GL11.glVertex2d(cx - s, cy + s);
        GL11.glEnd();
        GL11.glLineWidth(1.0f);
    }
}
