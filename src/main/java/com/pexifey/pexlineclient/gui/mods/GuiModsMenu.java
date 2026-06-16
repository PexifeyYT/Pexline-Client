package com.pexifey.pexlineclient.gui.mods;

import com.pexifey.pexlineclient.PexlineClient;
import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.*;
import com.pexifey.pexlineclient.util.AnimationUtil;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GuiModsMenu extends GuiScreen {

    // ── Layout ───────────────────────────────────────────────────────────────
    private static final int SIDEBAR_W = 140;
    private static final int HEADER_H  = 44;
    private static final int CARD_W    = 96;
    private static final int CARD_H    = 84;
    private static final int CARD_GAP  = 8;
    private static final int ACCENT_H  = 3;   // colored top stripe on enabled card

    // Panel colors (Badlion-inspired dark)
    private static final int C_BG       = 0xFF0D0D16;
    private static final int C_SIDEBAR  = 0xFF080810;
    private static final int C_HEADER   = 0xFF0A0A14;
    private static final int C_CARD     = 0xFF131320;
    private static final int C_CARD_HOV = 0xFF1A1A2E;
    private static final int C_CARD_SEL = 0xFF1E1840;
    private static final int C_BORDER   = 0xFF252535;
    private static final int C_ACCENT   = 0xFF8855FF;
    private static final int C_TEXT     = 0xFFDDDDEE;
    private static final int C_MUTED    = 0xFF666677;
    private static final int C_ENABLED  = 0xFF8855FF;
    private static final int C_DISABLED = 0xFF333344;

    // ── State ─────────────────────────────────────────────────────────────────
    private final AnimationUtil.Animator fadeIn = new AnimationUtil.Animator(0.0, 0.18);
    private int selectedFilter = 0;
    private Module selectedModule = null;
    private int cardScrollY = 0;
    private String searchQuery = "";
    private boolean searchFocused = false;
    private SliderSetting draggingSlider = null;
    private int sliderBarX, sliderBarW, sliderBarRy;

    private int PX, PY, PW, PH;
    private int contentX, contentY, contentW, contentH;

    private final GuiScreen parent;

    // Filter definitions
    private static final String[]   FILTER_LABELS = {"All", "HUD", "Render", "Gameplay", "Performance"};
    private static final Category[] FILTER_CATS   = {null, Category.HUD, Category.RENDER, Category.GAMEPLAY, Category.PERFORMANCE};

    public GuiModsMenu(GuiScreen parent) { this.parent = parent; }

    @Override
    public void initGui() {
        fadeIn.setTarget(1.0);
        cardScrollY = 0;
        selectedModule = null;
        PW = Math.min(width - 30, 860);
        PH = Math.min(height - 30, 580);
        PX = width  / 2 - PW / 2;
        PY = height / 2 - PH / 2;
        contentX = PX + SIDEBAR_W;
        contentY = PY + HEADER_H;
        contentW = PW - SIDEBAR_W;
        contentH = PH - HEADER_H;
    }

    @Override public void updateScreen() { fadeIn.tick(); }

    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public void drawScreen(int mx, int my, float pt) {
        float f = (float) fadeIn.getValue();

        // Full-screen dim
        RenderUtil.drawRect(0, 0, width, height, (int)(f * 0xCC) << 24);

        // Drop shadow
        RenderUtil.drawRect(PX + 6, PY + 6, PW, PH, 0x44000000);

        // Main panel
        RenderUtil.drawRect(PX, PY, PW, PH, C_BG);
        RenderUtil.drawBorder(PX, PY, PW, PH, 1, C_BORDER);

        drawHeader(mx, my);
        drawSidebar(mx, my);

        // Content area background
        RenderUtil.drawRect(contentX, contentY, contentW, contentH, C_BG);

        drawCardGrid(mx, my);

        if (selectedModule != null) {
            drawSettingsPanel(mx, my);
        }

        super.drawScreen(mx, my, pt);
    }

    // ── Header ───────────────────────────────────────────────────────────────
    private void drawHeader(int mx, int my) {
        RenderUtil.drawRect(PX, PY, PW, HEADER_H, C_HEADER);
        RenderUtil.drawRect(PX, PY + HEADER_H - 1, PW, 1, C_BORDER);

        // Hex logo
        drawMiniHex(PX + 20, PY + HEADER_H / 2, 11);

        // Brand
        FontUtil.drawStringWithShadow("PEXLINE", PX + 36, PY + 8, 0xFFFFFFFF);
        FontUtil.drawStringWithShadow("CLIENT",  PX + 36, PY + 19, C_ACCENT);

        // Tabs
        String[] tabs = {"Mods", "Settings"};
        int tabX = PX + 140;
        for (int i = 0; i < tabs.length; i++) {
            int tx = tabX + i * 76;
            boolean hov = mx >= tx && mx < tx + 70 && my >= PY + 8 && my < PY + HEADER_H - 4;
            boolean sel = (i == 0); // only Mods tab active for now
            int bg   = sel ? C_ACCENT : (hov ? 0xFF1A1A2E : 0);
            int tCol = sel ? 0xFFFFFFFF : (hov ? 0xFFCCCCFF : C_MUTED);
            if (bg != 0) RenderUtil.drawRoundedRect(tx, PY + 8, 70, HEADER_H - 14, 4, bg);
            FontUtil.drawCenteredString(tabs[i], tx + 35, PY + 14, tCol);
        }

        // Search bar
        int sw = 150, sh = 22, sx = PX + PW - sw - 36, sy = PY + (HEADER_H - sh) / 2;
        boolean sFoc = searchFocused;
        RenderUtil.drawRoundedRect(sx, sy, sw, sh, 4, sFoc ? 0xFF15152A : 0xFF0E0E1C);
        RenderUtil.drawBorder(sx, sy, sw, sh, 1, sFoc ? C_ACCENT : C_BORDER);
        String sDisp = searchQuery.isEmpty() ? "Search mods..." : searchQuery;
        int    sCol  = searchQuery.isEmpty() ? C_MUTED : C_TEXT;
        FontUtil.drawStringWithShadow(sDisp, sx + 8, sy + 6, sCol);
        if (sFoc && (System.currentTimeMillis() / 500) % 2 == 0) {
            int cx = sx + 8 + FontUtil.getStringWidth(searchQuery);
            RenderUtil.drawRect(cx, sy + 5, 1, sh - 10, 0xFFAA88FF);
        }

        // Close button
        int xbx = PX + PW - 26, xby = PY + 10;
        boolean xHov = mx >= xbx && mx < xbx + 16 && my >= xby && my < xby + 16;
        RenderUtil.drawRoundedRect(xbx, xby, 16, 16, 3, xHov ? 0xFFCC2233 : 0xFF1A1020);
        RenderUtil.drawBorder(xbx, xby, 16, 16, 1, xHov ? 0xFFFF4455 : C_BORDER);
        FontUtil.drawCenteredString("×", xbx + 8, xby + 4, 0xFFFFFFFF);
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────
    private void drawSidebar(int mx, int my) {
        RenderUtil.drawRect(PX, PY + HEADER_H, SIDEBAR_W, PH - HEADER_H, C_SIDEBAR);
        RenderUtil.drawRect(PX + SIDEBAR_W - 1, PY + HEADER_H, 1, PH - HEADER_H, C_BORDER);

        int sy = PY + HEADER_H + 14;
        FontUtil.drawStringWithShadow("CATEGORIES", PX + 14, sy, C_MUTED);
        sy += 18;

        for (int i = 0; i < FILTER_LABELS.length; i++) {
            boolean sel = (selectedFilter == i);
            boolean hov = !sel && mx >= PX + 8 && mx < PX + SIDEBAR_W - 8
                       && my >= sy && my < sy + 26;

            if (sel) {
                RenderUtil.drawRoundedRect(PX + 8, sy, SIDEBAR_W - 16, 26, 4, C_ACCENT);
            } else if (hov) {
                RenderUtil.drawRoundedRect(PX + 8, sy, SIDEBAR_W - 16, 26, 4, C_CARD_HOV);
            }

            // Color dot
            int dotCol = getCategoryColor(FILTER_CATS[i]);
            RenderUtil.drawCircle(PX + 20, sy + 13, 4, 8, sel ? 0xFFFFFFFF : dotCol);

            // Label
            int tCol = sel ? 0xFFFFFFFF : (hov ? C_TEXT : 0xFFAAAAAA);
            FontUtil.drawStringWithShadow(FILTER_LABELS[i], PX + 30, sy + 9, tCol);

            // Count badge
            List<Module> cat = getFilteredModules(i);
            long ena = 0; for (Module m : cat) if (m.isEnabled()) ena++;
            String cnt = ena + "/" + cat.size();
            int cntW = FontUtil.getStringWidth(cnt) + 6;
            int cntX = PX + SIDEBAR_W - 10 - cntW;
            RenderUtil.drawRoundedRect(cntX, sy + 7, cntW, 12, 3,
                    sel ? 0x44FFFFFF : 0xFF1A1A28);
            FontUtil.drawCenteredString(cnt, cntX + cntW / 2, sy + 9,
                    sel ? 0xFFFFFFFF : C_MUTED);

            sy += 30;
        }

        // Divider
        RenderUtil.drawRect(PX + 12, sy + 4, SIDEBAR_W - 24, 1, C_BORDER);
        sy += 16;

        // Edit GUI button
        int editY = PY + PH - 40;
        boolean editHov = mx >= PX + 12 && mx < PX + SIDEBAR_W - 12
                       && my >= editY && my < editY + 26;
        int eBg = editHov ? C_ACCENT : 0xFF161626;
        RenderUtil.drawRoundedRect(PX + 12, editY, SIDEBAR_W - 24, 26, 4, eBg);
        RenderUtil.drawBorder(PX + 12, editY, SIDEBAR_W - 24, 26, 1,
                editHov ? 0xFFAA77FF : C_BORDER);
        FontUtil.drawCenteredString("Edit GUI", PX + SIDEBAR_W / 2, editY + 9,
                editHov ? 0xFFFFFFFF : 0xFFAA88FF);
    }

    // ── Card Grid ─────────────────────────────────────────────────────────────
    private void drawCardGrid(int mx, int my) {
        List<Module> modules = getFiltered();
        int panelW = selectedModule != null ? contentW - 210 : contentW;
        int cols   = Math.max(1, (panelW - CARD_GAP) / (CARD_W + CARD_GAP));
        int startX = contentX + CARD_GAP;

        RenderUtil.scissor(contentX, contentY, panelW, contentH);

        int cx = startX, cy = contentY + CARD_GAP - cardScrollY;
        int col = 0;

        for (Module m : modules) {
            boolean vis = cy + CARD_H > contentY && cy < contentY + contentH;
            boolean hov = vis && mx >= cx && mx < cx + CARD_W && my >= cy && my < cy + CARD_H;
            boolean sel = (m == selectedModule);
            if (vis) drawCard(cx, cy, m, hov, sel);

            col++;
            if (col >= cols) { col = 0; cx = startX; cy += CARD_H + CARD_GAP; }
            else              { cx += CARD_W + CARD_GAP; }
        }

        if (modules.isEmpty()) {
            FontUtil.drawCenteredString("No modules found", contentX + panelW / 2,
                    contentY + contentH / 2 - 4, C_MUTED);
        }

        RenderUtil.scissorEnd();
    }

    private void drawCard(int x, int y, Module m, boolean hov, boolean sel) {
        boolean on = m.isEnabled();

        // Card background
        int bg = sel ? C_CARD_SEL : (hov ? C_CARD_HOV : C_CARD);
        RenderUtil.drawRoundedRect(x, y, CARD_W, CARD_H, 5, bg);

        // Border: brighter when enabled
        int border = on ? 0xFF3A2A5A : C_BORDER;
        if (sel) border = C_ACCENT;
        RenderUtil.drawBorder(x, y, CARD_W, CARD_H, 1, border);

        // Top accent bar (only when enabled)
        if (on) {
            RenderUtil.drawRoundedRect(x + 1, y + 1, CARD_W - 2, ACCENT_H, 4, C_ACCENT);
        }

        // Icon circle
        int icx = x + CARD_W / 2;
        int icy  = y + 30;
        int icR  = 18;
        int icBg = on ? 0xFF2A1A45 : 0xFF111120;
        RenderUtil.drawCircle(icx, icy, icR, 24, icBg);

        // Icon ring
        drawCircleOutline(icx, icy, icR, on ? C_ACCENT : C_DISABLED);

        // Abbreviation
        String abbr = abbrev(m.getName());
        int aCol = on ? 0xFFDDBBFF : C_MUTED;
        GL11.glPushMatrix();
        GL11.glTranslatef(icx, icy, 0);
        float sc = abbr.length() <= 2 ? 1.3f : 0.9f;
        GL11.glScalef(sc, sc, 1f);
        FontUtil.drawCenteredString(abbr, 0, -FontUtil.getFontHeight() / 2, aCol);
        GL11.glPopMatrix();

        // Module name
        String name = truncate(m.getName(), CARD_W - 10);
        FontUtil.drawCenteredString(name, x + CARD_W / 2, y + CARD_H - 26, on ? C_TEXT : 0xFF888899);

        // Toggle pill
        drawToggle(x + CARD_W / 2 - 16, y + CARD_H - 14, 32, 10, on);
    }

    private void drawToggle(int x, int y, int w, int h, boolean on) {
        int bg = on ? C_ACCENT : 0xFF1A1A2A;
        RenderUtil.drawRoundedRect(x, y, w, h, h / 2, bg);
        RenderUtil.drawBorder(x, y, w, h, 1, on ? 0xFFAA77FF : C_BORDER);
        int knobX = on ? x + w - h + 1 : x + 1;
        RenderUtil.drawCircle(knobX + (h - 2) / 2, y + h / 2, (h - 4) / 2, 10, 0xFFFFFFFF);
    }

    // ── Settings Panel ────────────────────────────────────────────────────────
    private void drawSettingsPanel(int mx, int my) {
        int sx = contentX + contentW - 208;
        int sw = 208;
        int sy = contentY;
        int sh = contentH;

        RenderUtil.drawRect(sx, sy, sw, sh, 0xFF0A0A14);
        RenderUtil.drawRect(sx, sy, 1, sh, C_BORDER);

        // Module header
        int hh = 36;
        RenderUtil.drawRect(sx, sy, sw, hh, C_HEADER);
        RenderUtil.drawRect(sx, sy + hh - 1, sw, 1, C_ACCENT);

        // Close X
        int xbx = sx + sw - 22, xby = sy + 8;
        boolean xHov = mx >= xbx && mx < xbx + 16 && my >= xby && my < xby + 16;
        RenderUtil.drawRoundedRect(xbx, xby, 16, 16, 3, xHov ? 0xFFCC2233 : 0xFF1A1020);
        FontUtil.drawCenteredString("×", xbx + 8, xby + 4, 0xFFFFFFFF);

        // Module name + category
        FontUtil.drawStringWithShadow(selectedModule.getName(), sx + 10, sy + 7, C_TEXT);
        String catName = selectedModule.getCategory().getDisplayName();
        int catCol = getCategoryColor(selectedModule.getCategory());
        FontUtil.drawStringWithShadow(catName, sx + 10, sy + 19, catCol);

        // Settings list
        RenderUtil.scissor(sx, sy + hh, sw, sh - hh);
        int ry = sy + hh + 8;

        List<Setting> settings = selectedModule.getSettings();
        if (settings.isEmpty()) {
            FontUtil.drawCenteredString("No settings", sx + sw / 2, sy + hh + 20, C_MUTED);
        }
        for (Setting s : settings) {
            ry = drawSetting(sx + 8, ry, sw - 16, mx, my, s);
            ry += 4;
        }
        RenderUtil.scissorEnd();
    }

    private int drawSetting(int x, int y, int w, int mx, int my, Setting s) {
        if (s instanceof BooleanSetting) {
            BooleanSetting bs = (BooleanSetting) s;
            boolean val = bs.getValue();
            boolean hov = mx >= x && mx < x + w && my >= y && my < y + 24;
            RenderUtil.drawRoundedRect(x, y, w, 24, 4, hov ? C_CARD_HOV : C_CARD);
            RenderUtil.drawBorder(x, y, w, 24, 1, val ? 0xFF3A2A5A : C_BORDER);
            FontUtil.drawStringWithShadow(s.getName(), x + 8, y + 8, C_TEXT);
            drawToggle(x + w - 40, y + 7, 32, 10, val);
            return y + 24;

        } else if (s instanceof SliderSetting) {
            SliderSetting ss = (SliderSetting) s;
            RenderUtil.drawRoundedRect(x, y, w, 34, 4, C_CARD);
            RenderUtil.drawBorder(x, y, w, 34, 1, C_BORDER);
            FontUtil.drawStringWithShadow(s.getName(), x + 8, y + 6, C_TEXT);
            String valStr = ss.getValueString();
            FontUtil.drawStringWithShadow(valStr,
                    x + w - FontUtil.getStringWidth(valStr) - 8, y + 6, 0xFFAA88FF);
            int bx = x + 8, bw2 = w - 16, by2 = y + 22;
            RenderUtil.drawRoundedRect(bx, by2, bw2, 5, 2, 0xFF1A1A2A);
            float pct = (float)((ss.getValue() - ss.getMin()) / (ss.getMax() - ss.getMin()));
            int fill = (int)(bw2 * pct);
            if (fill > 0) RenderUtil.drawRoundedRect(bx, by2, fill, 5, 2, C_ACCENT);
            RenderUtil.drawCircle(bx + fill, by2 + 2, 5, 10, 0xFFFFFFFF);
            sliderBarX = bx; sliderBarW = bw2; sliderBarRy = by2;
            return y + 34;

        } else if (s instanceof ModeSetting) {
            ModeSetting ms = (ModeSetting) s;
            boolean hov = mx >= x && mx < x + w && my >= y && my < y + 24;
            RenderUtil.drawRoundedRect(x, y, w, 24, 4, hov ? C_CARD_HOV : C_CARD);
            RenderUtil.drawBorder(x, y, w, 24, 1, C_BORDER);
            FontUtil.drawStringWithShadow(s.getName(), x + 8, y + 8, C_TEXT);
            String mv = "◄ " + ms.getValue() + " ►";
            FontUtil.drawStringWithShadow(mv, x + w - FontUtil.getStringWidth(mv) - 8, y + 8, 0xFFAA88FF);
            return y + 24;

        } else if (s instanceof ColorSetting) {
            ColorSetting cs = (ColorSetting) s;
            RenderUtil.drawRoundedRect(x, y, w, 24, 4, C_CARD);
            RenderUtil.drawBorder(x, y, w, 24, 1, C_BORDER);
            FontUtil.drawStringWithShadow(s.getName(), x + 8, y + 8, C_TEXT);
            RenderUtil.drawRoundedRect(x + w - 28, y + 5, 20, 14, 3, cs.getRGB());
            RenderUtil.drawBorder(x + w - 28, y + 5, 20, 14, 1, C_ACCENT);
            return y + 24;
        }
        return y;
    }

    // ─────────────────────────────────────────────────────────────────────────
    @Override
    protected void mouseClicked(int mx, int my, int mb) throws IOException {
        super.mouseClicked(mx, my, mb);

        // Close
        int xbx = PX + PW - 26, xby = PY + 10;
        if (mb == 0 && mx >= xbx && mx < xbx + 16 && my >= xby && my < xby + 16) {
            mc.displayGuiScreen(parent); return;
        }

        // Search bar
        int sw = 150, sh = 22, sx = PX + PW - sw - 36, sy = PY + (HEADER_H - sh) / 2;
        if (mb == 0 && mx >= sx && mx < sx + sw && my >= sy && my < sy + sh) {
            searchFocused = true; return;
        } else if (mb == 0) { searchFocused = false; }

        // Sidebar filters
        int filterY = PY + HEADER_H + 14 + 18;
        for (int i = 0; i < FILTER_LABELS.length; i++) {
            if (mb == 0 && mx >= PX + 8 && mx < PX + SIDEBAR_W - 8
                    && my >= filterY && my < filterY + 26) {
                selectedFilter = i; selectedModule = null; cardScrollY = 0; return;
            }
            filterY += 30;
        }

        // Edit GUI
        int editY = PY + PH - 40;
        if (mb == 0 && mx >= PX + 12 && mx < PX + SIDEBAR_W - 12
                && my >= editY && my < editY + 26) {
            mc.displayGuiScreen(new com.pexifey.pexlineclient.gui.hudeditor.GuiHudEditor()); return;
        }

        // Settings panel close X
        if (selectedModule != null) {
            int spx = contentX + contentW - 208;
            int xbx2 = spx + 208 - 22, xby2 = contentY + 8;
            if (mb == 0 && mx >= xbx2 && mx < xbx2 + 16 && my >= xby2 && my < xby2 + 16) {
                selectedModule = null; return;
            }
            handleSettingsClick(mx, my, mb);
        }

        // Card clicks
        List<Module> modules = getFiltered();
        int panelW = selectedModule != null ? contentW - 210 : contentW;
        int cols   = Math.max(1, (panelW - CARD_GAP) / (CARD_W + CARD_GAP));
        int cx2 = contentX + CARD_GAP, cy2 = contentY + CARD_GAP - cardScrollY, col = 0;

        for (Module m : modules) {
            if (my >= contentY && my < contentY + contentH
                    && mx >= cx2 && mx < cx2 + CARD_W
                    && my >= cy2 && my < cy2 + CARD_H) {

                // Toggle pill click
                int pillX = cx2 + CARD_W / 2 - 16, pillY = cy2 + CARD_H - 14;
                if (my >= pillY && my < pillY + 10 && mx >= pillX && mx < pillX + 32) {
                    m.toggle(); return;
                }
                // Card body → select/deselect for settings
                selectedModule = (selectedModule == m) ? null : m;
                return;
            }
            col++;
            if (col >= cols) { col = 0; cx2 = contentX + CARD_GAP; cy2 += CARD_H + CARD_GAP; }
            else              { cx2 += CARD_W + CARD_GAP; }
        }
    }

    private void handleSettingsClick(int mx, int my, int mb) {
        if (selectedModule == null) return;
        int spx = contentX + contentW - 208 + 8;
        int sw  = 192;
        int ry  = contentY + 36 + 8 + 4;

        for (Setting s : selectedModule.getSettings()) {
            if (s instanceof BooleanSetting) {
                if (mb == 0 && mx >= spx && mx < spx + sw && my >= ry && my < ry + 24)
                    ((BooleanSetting) s).toggle();
                ry += 28;
            } else if (s instanceof SliderSetting) {
                SliderSetting ss = (SliderSetting) s;
                int bx = spx, bw2 = sw - 16, by2 = ry + 22;
                if (mx >= bx && mx < bx + bw2 && my >= by2 - 6 && my < by2 + 12) {
                    float pct = Math.max(0f, Math.min(1f, (float)(mx - bx) / bw2));
                    ss.setValue(ss.getMin() + (ss.getMax() - ss.getMin()) * pct);
                    draggingSlider = ss; sliderBarX = bx; sliderBarW = bw2;
                }
                ry += 38;
            } else if (s instanceof ModeSetting) {
                ModeSetting ms = (ModeSetting) s;
                if (mx >= spx && mx < spx + sw && my >= ry && my < ry + 24) {
                    if (mb == 0) ms.cycle();
                    else if (mb == 1) ms.setIndex(ms.getIndex() == 0 ? ms.getModes().length - 1 : ms.getIndex() - 1);
                }
                ry += 28;
            } else if (s instanceof ColorSetting) {
                ry += 28;
            }
        }
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) {
        super.mouseReleased(mx, my, state);
        draggingSlider = null;
    }

    @Override
    protected void mouseClickMove(int mx, int my, int btn, long time) {
        super.mouseClickMove(mx, my, btn, time);
        if (draggingSlider != null && sliderBarW > 0) {
            float pct = Math.max(0f, Math.min(1f, (float)(mx - sliderBarX) / sliderBarW));
            draggingSlider.setValue(draggingSlider.getMin() + (draggingSlider.getMax() - draggingSlider.getMin()) * pct);
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int dw = org.lwjgl.input.Mouse.getEventDWheel();
        if (dw != 0) cardScrollY = Math.max(0, cardScrollY - dw / 3);
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (key == 1) { mc.displayGuiScreen(parent); return; }
        if (searchFocused) {
            if (key == 14 && !searchQuery.isEmpty())
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
            else if (c >= 32 && c < 127)
                searchQuery += c;
        }
    }

    @Override public boolean doesGuiPauseGame() { return false; }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private List<Module> getFiltered() {
        List<Module> base = getFilteredModules(selectedFilter);
        if (searchQuery.isEmpty()) return base;
        List<Module> out = new ArrayList<>();
        for (Module m : base)
            if (m.getName().toLowerCase().contains(searchQuery.toLowerCase())) out.add(m);
        return out;
    }

    private List<Module> getFilteredModules(int idx) {
        List<Module> all = PexlineClient.getInstance().getModuleManager().getModules();
        if (idx == 0 || FILTER_CATS[idx] == null) return all;
        List<Module> res = new ArrayList<>();
        for (Module m : all) if (m.getCategory() == FILTER_CATS[idx]) res.add(m);
        return res;
    }

    private int getCategoryColor(Category cat) {
        if (cat == null)              return 0xFFAAAAAA;
        switch (cat) {
            case HUD:         return 0xFF55AAFF;
            case RENDER:      return 0xFF55FF99;
            case GAMEPLAY:    return 0xFFFFAA33;
            case PERFORMANCE: return 0xFFFF5555;
            default:          return 0xFFAAAAAA;
        }
    }

    private String abbrev(String name) {
        switch (name) {
            case "FPS":             return "FPS";
            case "CPS":             return "CPS";
            case "Keystrokes":      return "KEY";
            case "Coordinates":     return "XYZ";
            case "Clock":           return "CLK";
            case "Direction":       return "DIR";
            case "Ping":            return "PNG";
            case "Armor Status":    return "ARM";
            case "Potion Effects":  return "POT";
            case "Combo Counter":   return "CMB";
            case "Speed":           return "SPD";
            case "Uptime":          return "UPT";
            case "Scoreboard":      return "SCB";
            case "Boss Bar":        return "BSS";
            case "Reach Display":   return "RCH";
            case "Item Counter":    return "ITM";
            case "Custom Crosshair":return "CH";
            case "FOV Changer":     return "FOV";
            case "Chunk Borders":   return "CHK";
            case "Weather Changer": return "WTH";
            case "Time Changer":    return "TME";
            case "Fullbright":      return "FB";
            case "Zoom":            return "ZM";
            case "Toggle Sprint":   return "SPR";
            case "FPS Boost":       return "BST";
            case "Entity Culling":  return "CUL";
            default:
                String[] p = name.split(" ");
                if (p.length >= 2) return (p[0].charAt(0) + "" + p[1].charAt(0)).toUpperCase();
                return name.length() >= 3 ? name.substring(0, 3).toUpperCase() : name.toUpperCase();
        }
    }

    private String truncate(String s, int maxW) {
        if (FontUtil.getStringWidth(s) <= maxW) return s;
        while (FontUtil.getStringWidth(s + "..") > maxW && s.length() > 1)
            s = s.substring(0, s.length() - 1);
        return s + "..";
    }

    private void drawMiniHex(int cx, int cy, int r) {
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.color(0.53f, 0.33f, 1.0f, 1.0f);
        GL11.glBegin(GL11.GL_TRIANGLE_FAN);
        GL11.glVertex2d(cx, cy);
        for (int i = 0; i <= 6; i++) {
            double a = Math.toRadians(60 * i - 30);
            GL11.glVertex2d(cx + r * Math.cos(a), cy + r * Math.sin(a));
        }
        GL11.glEnd();
        GlStateManager.color(0.67f, 0.47f, 1.0f, 1.0f);
        GL11.glLineWidth(1.5f);
        GL11.glBegin(GL11.GL_LINE_LOOP);
        for (int i = 0; i < 6; i++) {
            double a = Math.toRadians(60 * i - 30);
            GL11.glVertex2d(cx + r * Math.cos(a), cy + r * Math.sin(a));
        }
        GL11.glEnd();
        GL11.glLineWidth(1f);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glPushMatrix();
        GL11.glTranslatef(cx, cy, 0);
        GL11.glScalef(0.75f, 0.75f, 1f);
        FontUtil.drawCenteredString("P", 0, -FontUtil.getFontHeight() / 2, 0xFFFFFFFF);
        GL11.glPopMatrix();
    }

    private void drawCircleOutline(int cx, int cy, int r, int color) {
        double rc = ((color >> 16) & 0xFF) / 255.0, gc = ((color >> 8) & 0xFF) / 255.0,
               bc = (color & 0xFF) / 255.0, ac = ((color >> 24) & 0xFF) / 255.0;
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.color((float)rc, (float)gc, (float)bc, (float)ac);
        GL11.glLineWidth(1.5f);
        GL11.glBegin(GL11.GL_LINE_LOOP);
        for (int i = 0; i < 24; i++) {
            double a = 2 * Math.PI * i / 24;
            GL11.glVertex2d(cx + Math.cos(a) * r, cy + Math.sin(a) * r);
        }
        GL11.glEnd();
        GL11.glLineWidth(1f);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }
}
