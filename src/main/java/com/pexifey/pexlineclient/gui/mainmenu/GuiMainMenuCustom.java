package com.pexifey.pexlineclient.gui.mainmenu;

import com.pexifey.pexlineclient.util.AnimationUtil;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GuiMainMenuCustom extends GuiScreen {

    // Particle: {x, y, vx, vy, alpha, size}
    private final List<float[]> particles = new ArrayList<>();
    private final Random rand = new Random();
    private final AnimationUtil.Animator fadeIn = new AnimationUtil.Animator(0.0, 0.10);
    private long startTime;

    // Button layout
    private static final int BTN_W = 200;
    private static final int BTN_H = 24;
    private static final int BTN_HALF = 96;

    // Button IDs
    private static final int BTN_SP   = 0;
    private static final int BTN_MP   = 1;
    private static final int BTN_OPT  = 2;
    private static final int BTN_QUIT = 3;

    private int[][] btnRects; // {x,y,w,h}
    private final String[] btnLabels = {"Singleplayer", "Multiplayer", "PexLine Options", "Quit Game"};

    @Override
    public void initGui() {
        startTime = System.currentTimeMillis();
        fadeIn.setTarget(1.0);
        particles.clear();
        for (int i = 0; i < 60; i++) spawnParticle();

        int cx   = width / 2;
        int btnY = height / 2 + 40;
        int gap  = 6;

        btnRects = new int[][]{
            {cx - BTN_W / 2, btnY,                 BTN_W,    BTN_H},
            {cx - BTN_W / 2, btnY + BTN_H + gap,  BTN_W,    BTN_H},
            {cx - BTN_W / 2, btnY + (BTN_H + gap) * 2, BTN_HALF, BTN_H},
            {cx + BTN_W / 2 - BTN_HALF, btnY + (BTN_H + gap) * 2, BTN_HALF, BTN_H}
        };
    }

    private void spawnParticle() {
        int w = width  > 0 ? width  : 854;
        int h = height > 0 ? height : 480;
        float px    = rand.nextFloat() * w;
        float py    = rand.nextFloat() * h;
        float vx    = (rand.nextFloat() - 0.5f) * 0.35f;
        float vy    = (rand.nextFloat() - 0.5f) * 0.35f;
        float alpha = 0.15f + rand.nextFloat() * 0.35f;
        float size  = 1.5f + rand.nextFloat() * 2.5f;
        particles.add(new float[]{px, py, vx, vy, alpha, size});
    }

    @Override
    public void updateScreen() {
        fadeIn.tick();
        for (float[] p : particles) {
            p[0] += p[2];  p[1] += p[3];
            if (p[0] < 0)     { p[0] = 0;      p[2] =  Math.abs(p[2]); }
            if (p[0] > width) { p[0] = width;   p[2] = -Math.abs(p[2]); }
            if (p[1] < 0)     { p[1] = 0;       p[3] =  Math.abs(p[3]); }
            if (p[1] > height){ p[1] = height;  p[3] = -Math.abs(p[3]); }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        float f = (float) fadeIn.getValue();
        long t  = System.currentTimeMillis() - startTime;

        // ── Background ───────────────────────────────────────────────────
        RenderUtil.drawGradientRect(0, 0, width, height, 0xFF060412, 0xFF0E0B20);

        // Radial-ish highlight behind logo
        int cx = width / 2;
        int cy = height / 2 - 40;
        for (int r = 120; r > 0; r -= 4) {
            int a = (int)(f * 12 * (1.0f - r / 120.0f));
            RenderUtil.drawCircle(cx, cy, r, 24, (a << 24) | 0x7744CC);
        }

        // ── Particles + connection lines ─────────────────────────────────
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        for (int i = 0; i < particles.size(); i++) {
            float[] pi = particles.get(i);
            for (int j = i + 1; j < particles.size(); j++) {
                float[] pj = particles.get(j);
                float dx = pi[0] - pj[0];
                float dy = pi[1] - pj[1];
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                if (dist < 90f) {
                    int la = (int)(f * pi[4] * pj[4] * 255 * (1f - dist / 90f) * 0.4f);
                    if (la > 4) RenderUtil.drawLine(pi[0], pi[1], pj[0], pj[1], 0.5f, (la << 24) | 0x9966FF);
                }
            }
            int pa = (int)(f * pi[4] * 255);
            RenderUtil.drawCircle(pi[0], pi[1], pi[5], 8, (pa << 24) | 0xAA88FF);
        }

        // ── Logo hexagon ─────────────────────────────────────────────────
        float logoY = height / 2f - 90 + (float)(Math.sin(t / 1800.0) * 4);
        drawHexLogo(cx, (int) logoY, 32, f);

        // ── Title ────────────────────────────────────────────────────────
        int titleY = (int) logoY + 42;
        GL11.glPushMatrix();
        GL11.glTranslatef(cx, titleY, 0);
        GL11.glScalef(2.2f, 2.2f, 1f);
        FontUtil.drawCenteredString("PEXLINE CLIENT", 0, 0, blendColor(0xFFCC99FF, 0xFFFFFFFF, 0.6f));
        GL11.glPopMatrix();

        // Glow line under title
        int lw = 200;
        RenderUtil.drawGradientRect(cx - lw, titleY + 20, lw, 1, 0x00AA88FF, 0xFFAA88FF);
        RenderUtil.drawGradientRect(cx,      titleY + 20, lw, 1, 0xFFAA88FF, 0x00AA88FF);

        // Subtitle
        FontUtil.drawCenteredString("The ultimate all-in-one mod client for Minecraft",
                cx, titleY + 26, withAlpha(0xFFBB99EE, (int)(f * 180)));

        // ── Buttons ──────────────────────────────────────────────────────
        for (int i = 0; i < 4; i++) {
            int bx = btnRects[i][0], by = btnRects[i][1];
            int bw = btnRects[i][2], bh = btnRects[i][3];
            boolean hov = mouseX >= bx && mouseX < bx + bw && mouseY >= by && mouseY < by + bh;
            drawButton(bx, by, bw, bh, btnLabels[i], hov, f);
        }

        // ── Top-right "by Pexifey" ────────────────────────────────────
        String tag = "by Pexifey";
        int tw = FontUtil.getStringWidth(tag) + 16;
        int tx = width - tw - 6;
        RenderUtil.drawRoundedRect(tx, 5, tw, 16, 4, 0xBB1A1535);
        RenderUtil.drawBorder(tx, 5, tw, 16, 1, 0xFF9966FF);
        FontUtil.drawStringWithShadow(tag, tx + 8, 9, 0xFFCC99FF);

        // ── Bottom-left version ──────────────────────────────────────────
        FontUtil.drawStringWithShadow("PexLine Client v1.0.0  |  Minecraft 1.8.9",
                6, height - 13, 0xFF554477);
    }

    private void drawButton(int x, int y, int w, int h, String label, boolean hov, float alpha) {
        int bg     = hov ? 0xFF442288 : 0xDD1A1040;
        int border = hov ? 0xFFCC99FF : 0xFF9966FF;
        int text   = hov ? 0xFFFFFFFF : 0xFFDDCCFF;

        if (hov) {
            // Outer glow
            RenderUtil.drawRoundedRect(x - 1, y - 1, w + 2, h + 2, 5, 0x339966FF);
        }
        RenderUtil.drawRoundedRect(x, y, w, h, 4, bg);
        // Left accent strip
        RenderUtil.drawRoundedRect(x, y + 4, 2, h - 8, 1, border);
        RenderUtil.drawBorder(x, y, w, h, 1, border);
        FontUtil.drawCenteredString(label, x + w / 2, y + (h - FontUtil.getFontHeight()) / 2, text);
    }

    private void drawHexLogo(int cx, int cy, int r, float alpha) {
        // Outer hex glow
        for (int ring = r + 8; ring > r; ring--) {
            int a = (int)(alpha * 30 * (r + 8 - ring) / 8f);
            drawHexagon(cx, cy, ring, (a << 24) | 0x9966FF);
        }
        // Filled hexagon
        drawHexFilled(cx, cy, r, (int)(alpha * 0xFF) << 24 | 0x220E1C3C);
        // Hex border
        drawHexagon(cx, cy, r, (int)(alpha * 0xFF) << 24 | 0xFF9966FF);
        drawHexagon(cx, cy, r - 3, (int)(alpha * 0x88) << 24 | 0xFFCC99FF);
        // Letter P
        GL11.glPushMatrix();
        GL11.glTranslatef(cx, cy, 0);
        GL11.glScalef(1.8f, 1.8f, 1f);
        FontUtil.drawCenteredString("P", 0, -FontUtil.getFontHeight() / 2, (int)(alpha * 0xFF) << 24 | 0xFFFFFFFF);
        GL11.glPopMatrix();
    }

    private void drawHexagon(int cx, int cy, int r, int color) {
        double ar = ((color >> 16) & 0xFF) / 255.0;
        double ag = ((color >> 8)  & 0xFF) / 255.0;
        double ab = (color & 0xFF) / 255.0;
        double aa = ((color >> 24) & 0xFF) / 255.0;
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.color((float)ar,(float)ag,(float)ab,(float)aa);
        GL11.glLineWidth(2f);
        GL11.glBegin(GL11.GL_LINE_LOOP);
        for (int i = 0; i < 6; i++) {
            double angle = Math.PI / 180.0 * (60 * i - 30);
            GL11.glVertex2d(cx + r * Math.cos(angle), cy + r * Math.sin(angle));
        }
        GL11.glEnd();
        GL11.glLineWidth(1f);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    private void drawHexFilled(int cx, int cy, int r, int color) {
        double ar = ((color >> 16) & 0xFF) / 255.0;
        double ag = ((color >> 8)  & 0xFF) / 255.0;
        double ab = (color & 0xFF) / 255.0;
        double aa = ((color >> 24) & 0xFF) / 255.0;
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.color((float)ar,(float)ag,(float)ab,(float)aa);
        GL11.glBegin(GL11.GL_TRIANGLE_FAN);
        GL11.glVertex2d(cx, cy);
        for (int i = 0; i <= 6; i++) {
            double angle = Math.PI / 180.0 * (60 * i - 30);
            GL11.glVertex2d(cx + r * Math.cos(angle), cy + r * Math.sin(angle));
        }
        GL11.glEnd();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    private int blendColor(int a, int b, float t) {
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab2 = a & 0xFF, aa = (a >> 24) & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb2 = b & 0xFF, ba = (b >> 24) & 0xFF;
        return ((int)(aa+(ba-aa)*t) << 24)|((int)(ar+(br-ar)*t) << 16)|((int)(ag+(bg-ag)*t) << 8)|(int)(ab2+(bb2-ab2)*t);
    }

    private int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (Math.max(0, Math.min(255, alpha)) << 24);
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        super.mouseClicked(mx, my, btn);
        if (btn != 0) return;
        for (int i = 0; i < 4; i++) {
            int bx = btnRects[i][0], by = btnRects[i][1];
            int bw = btnRects[i][2], bh = btnRects[i][3];
            if (mx >= bx && mx < bx + bw && my >= by && my < by + bh) {
                handleBtn(i); return;
            }
        }
    }

    private void handleBtn(int id) {
        switch (id) {
            case BTN_SP:   mc.displayGuiScreen(new GuiSelectWorld(this)); break;
            case BTN_MP:   mc.displayGuiScreen(new GuiMultiplayer(this)); break;
            case BTN_OPT:  mc.displayGuiScreen(new com.pexifey.pexlineclient.gui.mods.GuiModsMenu(this)); break;
            case BTN_QUIT: mc.shutdown(); break;
        }
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
