package com.pexifey.pexlineclient.gui.escapemenu;

import com.pexifey.pexlineclient.util.AnimationUtil;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.*;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

import java.io.IOException;

public class GuiEscapeMenuCustom extends GuiScreen {

    private final AnimationUtil.Animator scaleAnim = new AnimationUtil.Animator(0.85, 0.18);
    private final AnimationUtil.Animator fadeAnim  = new AnimationUtil.Animator(0.0,  0.18);

    // Panel dimensions
    private static final int PW = 220;
    private static final int PH = 200;

    // Buttons inside panel
    private static final int BTN_BACK   = 0;
    private static final int BTN_OPT    = 1;
    private static final int BTN_ACHIEV = 2;
    private static final int BTN_DISC   = 3;

    private static final String[] LABELS = {"Back to Game", "Options", "Achievements", "Disconnect"};
    private static final int[] LABEL_COLORS = {0xFF88FF88, 0xFFDDCCFF, 0xFFDDCCFF, 0xFFFF7777};

    private int[][] btnRects;
    private int panelX, panelY;

    @Override
    public void initGui() {
        scaleAnim.setTarget(1.0);
        fadeAnim.setTarget(1.0);

        panelX = width  / 2 - PW / 2;
        panelY = height / 2 - PH / 2;

        int bx = panelX + 16;
        int bw = PW - 32;
        int bh = 22;
        int gap = 6;
        int startY = panelY + 56;

        btnRects = new int[][]{
            {bx,           startY,              bw,          bh + 4},  // Back (taller, primary)
            {bx,           startY + bh + 4 + gap + 8,    (bw - gap) / 2, bh},  // Options
            {bx + (bw - gap) / 2 + gap, startY + bh + 4 + gap + 8, (bw - gap) / 2, bh},  // Achievements
            {bx,           startY + (bh + 4 + gap + 8) + bh + gap, bw, bh},   // Disconnect
        };
    }

    @Override
    public void updateScreen() {
        scaleAnim.tick();
        fadeAnim.tick();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        float f = (float) fadeAnim.getValue();
        float s = (float) scaleAnim.getValue();

        // Dark overlay
        int oa = (int)(f * 0xAA);
        RenderUtil.drawRect(0, 0, width, height, (oa << 24));

        // Scale panel from center
        GL11.glPushMatrix();
        GL11.glTranslatef(width / 2f, height / 2f, 0);
        GL11.glScalef(s, s, 1f);
        GL11.glTranslatef(-width / 2f, -height / 2f, 0);

        int px = panelX, py = panelY;

        // Panel shadow
        RenderUtil.drawRoundedRect(px + 4, py + 4, PW, PH, 8, 0x44000000);
        // Panel body
        RenderUtil.drawRoundedRect(px, py, PW, PH, 8, (int)(f * 0xEE) << 24 | 0x100C1E);
        // Panel border
        RenderUtil.drawBorder(px, py, PW, PH, 1, 0xFF9966FF);

        // Header bar
        RenderUtil.drawRoundedRect(px, py, PW, 42, 8, 0xFF16102E);
        RenderUtil.drawRect(px, py + 36, PW, 6, 0xFF16102E); // square bottom corners
        RenderUtil.drawRect(px, py + 41, PW, 1, 0xFF9966FF);  // separator line

        // Hex logo in header (small)
        drawMiniHex(px + 20, py + 21, 12);

        // "PEXLINE CLIENT" in header
        FontUtil.drawStringWithShadow("PEXLINE CLIENT", px + 36, py + 16, 0xFFFFFFFF);
        FontUtil.drawStringWithShadow("Paused", px + 36, py + 28, 0xFF9977BB);

        // X close button
        int xbx = px + PW - 20, xby = py + 8;
        boolean xHov = mouseX >= xbx && mouseX < xbx + 14 && mouseY >= xby && mouseY < xby + 14;
        RenderUtil.drawRoundedRect(xbx, xby, 14, 14, 3, xHov ? 0xFFCC2222 : 0xFF441133);
        RenderUtil.drawBorder(xbx, xby, 14, 14, 1, xHov ? 0xFFFF5555 : 0xFF882255);
        FontUtil.drawCenteredString("×", xbx + 7, xby + 3, 0xFFFFFFFF);

        // Buttons
        for (int i = 0; i < 4; i++) {
            int bx2 = btnRects[i][0], by2 = btnRects[i][1];
            int bw2 = btnRects[i][2], bh2 = btnRects[i][3];
            boolean hov = mouseX >= bx2 && mouseX < bx2 + bw2 && mouseY >= by2 && mouseY < by2 + bh2;
            drawEscBtn(bx2, by2, bw2, bh2, LABELS[i], LABEL_COLORS[i], hov, i == 0);
        }

        GL11.glPopMatrix();
    }

    private void drawEscBtn(int x, int y, int w, int h, String label, int textCol, boolean hov, boolean primary) {
        int bg, border;
        if (primary) {
            bg     = hov ? 0xFF553399 : 0xFF3D2070;
            border = hov ? 0xFFCC99FF : 0xFF9966FF;
        } else if (label.equals("Disconnect")) {
            bg     = hov ? 0xFF661111 : 0xFF3D0A0A;
            border = hov ? 0xFFFF5555 : 0xFF882222;
        } else {
            bg     = hov ? 0xFF2A2045 : 0xFF1E1835;
            border = hov ? 0xFFAA88FF : 0xFF664499;
        }
        if (hov) RenderUtil.drawRoundedRect(x - 1, y - 1, w + 2, h + 2, 5, 0x339966FF);
        RenderUtil.drawRoundedRect(x, y, w, h, 4, bg);
        RenderUtil.drawBorder(x, y, w, h, 1, border);
        if (primary) RenderUtil.drawRoundedRect(x + 1, y + 1, 2, h - 2, 1, 0xFF9966FF);
        FontUtil.drawCenteredString(label, x + w / 2, y + (h - FontUtil.getFontHeight()) / 2, textCol);
    }

    private void drawMiniHex(int cx, int cy, int r) {
        double ar = 0.6, ag = 0.4, ab = 1.0, aa = 1.0;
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
        GlStateManager.color(0.8f, 0.6f, 1.0f, 1.0f);
        GL11.glLineWidth(1.5f);
        GL11.glBegin(GL11.GL_LINE_LOOP);
        for (int i = 0; i < 6; i++) {
            double angle = Math.PI / 180.0 * (60 * i - 30);
            GL11.glVertex2d(cx + r * Math.cos(angle), cy + r * Math.sin(angle));
        }
        GL11.glEnd();
        GL11.glLineWidth(1f);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glPushMatrix();
        GL11.glTranslatef(cx, cy, 0);
        GL11.glScalef(0.8f, 0.8f, 1f);
        FontUtil.drawCenteredString("P", 0, -FontUtil.getFontHeight() / 2, 0xFFFFFFFF);
        GL11.glPopMatrix();
    }

    @Override
    protected void mouseClicked(int mx, int my, int mb) throws IOException {
        super.mouseClicked(mx, my, mb);
        if (mb != 0) return;

        // X button
        int xbx = panelX + PW - 20, xby = panelY + 8;
        if (mx >= xbx && mx < xbx + 14 && my >= xby && my < xby + 14) {
            mc.displayGuiScreen(null); mc.setIngameFocus(); return;
        }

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
            case BTN_BACK:
                mc.displayGuiScreen(null); mc.setIngameFocus(); break;
            case BTN_OPT:
                mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings)); break;
            case BTN_ACHIEV:
                try {
                    Class<?> cls = Class.forName("net.minecraft.client.gui.GuiAchievements");
                    java.lang.reflect.Constructor<?> ctor = cls.getConstructor(
                            GuiScreen.class, net.minecraft.stats.StatFileWriter.class);
                    mc.displayGuiScreen((GuiScreen) ctor.newInstance(this, mc.thePlayer.getStatFileWriter()));
                } catch (Exception ex) {
                    mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings));
                }
                break;
            case BTN_DISC:
                mc.theWorld.sendQuittingDisconnectingPacket();
                mc.loadWorld((WorldClient) null);
                mc.displayGuiScreen(new GuiMainMenu()); break;
        }
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (key == 1) { mc.displayGuiScreen(null); mc.setIngameFocus(); }
    }

    @Override
    public boolean doesGuiPauseGame() { return true; }
}
