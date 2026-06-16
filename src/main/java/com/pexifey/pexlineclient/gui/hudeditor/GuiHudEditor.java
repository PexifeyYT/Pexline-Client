package com.pexifey.pexlineclient.gui.hudeditor;

import com.pexifey.pexlineclient.PexlineClient;
import com.pexifey.pexlineclient.gui.mods.GuiModsMenu;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.*;

public class GuiHudEditor extends GuiScreen {

    private Module draggingModule = null;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;
    private Module hoveredModule = null;

    private static final int GRID  = 10;
    private static final int BTN_W = 120;
    private static final int BTN_H = 22;

    private int modsbnX;
    private int modsbnY;

    // Undo / redo stacks  — each entry is a snapshot of all module positions
    private final Deque<Map<Module, int[]>> undoStack = new ArrayDeque<>();
    private final Deque<Map<Module, int[]>> redoStack = new ArrayDeque<>();
    private static final int MAX_UNDO = 30;

    @Override
    public void initGui() {}

    // ── Snapshot helpers ──────────────────────────────────────────────────────
    // Snapshot: {x, y, enabled(0/1)}
    private Map<Module, int[]> snapshot() {
        List<Module> modules = PexlineClient.getInstance().getModuleManager().getModules();
        Map<Module, int[]> snap = new LinkedHashMap<>();
        for (Module m : modules) snap.put(m, new int[]{m.getX(), m.getY(), m.isEnabled() ? 1 : 0});
        return snap;
    }

    private void pushUndo(Map<Module, int[]> before) {
        if (undoStack.size() >= MAX_UNDO) undoStack.pollFirst();
        undoStack.push(before);
        redoStack.clear();
    }

    private void applySnapshot(Map<Module, int[]> snap) {
        for (Map.Entry<Module, int[]> e : snap.entrySet()) {
            Module m = e.getKey();
            m.setX(e.getValue()[0]);
            m.setY(e.getValue()[1]);
            boolean shouldEnable = e.getValue()[2] == 1;
            if (m.isEnabled() != shouldEnable) {
                m.setEnabled(shouldEnable);
                if (shouldEnable) m.onEnable(); else m.onDisable();
            }
        }
    }

    // ── Draw ─────────────────────────────────────────────────────────────────
    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // Dark transparent overlay
        RenderUtil.drawRect(0, 0, width, height, 0xAA000000);

        // Grid dots
        for (int gx = 0; gx < width; gx += GRID) {
            for (int gy = 0; gy < height; gy += GRID) {
                RenderUtil.drawRect(gx, gy, 1, 1, 0x33AA88FF);
            }
        }

        // Top bar
        RenderUtil.drawRect(0, 0, width, 20, 0xCC0D0D1A);
        RenderUtil.drawRect(0, 19, width, 1, 0xFF7744CC);

        String title = "HUD Editor  —  Drag to move  ·  X to hide  ·  Ctrl+Z undo  ·  Ctrl+Shift+Z redo";
        FontUtil.drawCenteredString(title, width / 2, 6, 0xFFAA88FF);

        // Mods button (center top)
        modsbnY = 30;
        modsbnX = width / 2 - BTN_W / 2;
        boolean modsHov = mouseX >= modsbnX && mouseX <= modsbnX + BTN_W
                       && mouseY >= modsbnY && mouseY <= modsbnY + BTN_H;
        RenderUtil.drawRoundedRect(modsbnX, modsbnY, BTN_W, BTN_H, 5,
                modsHov ? 0xEE6644CC : 0xCC443388);
        RenderUtil.drawBorder(modsbnX, modsbnY, BTN_W, BTN_H, 1,
                modsHov ? 0xFFCC99FF : 0xFFAA88FF);
        FontUtil.drawCenteredString("✦ Mods Menu", modsbnX + BTN_W / 2, modsbnY + 7,
                modsHov ? 0xFFFFFFFF : 0xFFDDCCFF);

        ScaledResolution res = new ScaledResolution(mc);
        List<Module> modules = PexlineClient.getInstance().getModuleManager().getModules();
        hoveredModule = null;

        for (Module m : modules) {
            if (!m.isEnabled() || !m.isHudPositionable()) continue;
            int mx = m.getX();
            int my = m.getY();

            m.onRender(res);

            int mw = m.getWidth();
            int mh = m.getHeight();

            boolean isDragging = (m == draggingModule);
            boolean isHovered  = !isDragging
                && mouseX >= mx && mouseX <= mx + mw
                && mouseY >= my && mouseY <= my + mh;

            if (isHovered) hoveredModule = m;

            int borderCol = isDragging ? 0xFFAA88FF : (isHovered ? 0xFFCC99FF : 0x66AA88FF);
            RenderUtil.drawBorder(mx, my, mw, mh, 1, borderCol);

            if (isDragging) {
                int snapX = snap(mx);
                int snapY = snap(my);
                if (snapX != mx) RenderUtil.drawLine(snapX, 0, snapX, height, 1.0f, 0x66AA88FF);
                if (snapY != my) RenderUtil.drawLine(0, snapY, width, snapY, 1.0f, 0x66AA88FF);
            }

            // X button (top-right corner of module)
            int xBtnX = mx + mw - 9;
            int xBtnY = my - 1;
            boolean xHov = mouseX >= xBtnX && mouseX <= xBtnX + 9
                        && mouseY >= xBtnY && mouseY <= xBtnY + 9;
            RenderUtil.drawRoundedRect(xBtnX, xBtnY, 9, 9, 2,
                    xHov ? 0xFFCC3333 : 0xAA882222);
            FontUtil.drawCenteredString("×", xBtnX + 4, xBtnY + 1,
                    xHov ? 0xFFFFFFFF : 0xFFCCCCCC);
        }

        // Tooltip
        if (hoveredModule != null && draggingModule == null) {
            String tip = hoveredModule.getName() + " — " + hoveredModule.getDescription();
            int tw = FontUtil.getStringWidth(tip) + 8;
            int th = 14;
            int tx = mouseX + 8;
            int ty = mouseY - 18;
            if (tx + tw > width) tx = mouseX - tw - 4;
            if (ty < 0)          ty = mouseY + 4;
            RenderUtil.drawRoundedRect(tx, ty, tw, th, 3, 0xEE16213E);
            RenderUtil.drawBorder(tx, ty, tw, th, 1, 0xFFAA88FF);
            FontUtil.drawStringWithShadow(tip, tx + 4, ty + 3, 0xFFFFFFFF);
        }
    }

    // ── Mouse ─────────────────────────────────────────────────────────────────
    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);

        if (mouseButton == 0
                && mouseX >= modsbnX && mouseX <= modsbnX + BTN_W
                && mouseY >= modsbnY && mouseY <= modsbnY + BTN_H) {
            mc.displayGuiScreen(new GuiModsMenu(this));
            return;
        }

        List<Module> modules = PexlineClient.getInstance().getModuleManager().getModules();

        if (mouseButton == 0) {
            // X buttons
            for (Module m : modules) {
                if (!m.isEnabled() || !m.isHudPositionable()) continue;
                int xBtnX = m.getX() + m.getWidth() - 9;
                int xBtnY = m.getY() - 1;
                if (mouseX >= xBtnX && mouseX <= xBtnX + 9
                        && mouseY >= xBtnY && mouseY <= xBtnY + 9) {
                    Map<Module, int[]> before = snapshot();
                    m.setEnabled(false);
                    m.onDisable();
                    pushUndo(before);
                    PexlineClient.getInstance().getModuleManager().save();
                    return;
                }
            }

            // Start drag — snapshot before moving
            for (int i = modules.size() - 1; i >= 0; i--) {
                Module m = modules.get(i);
                if (!m.isEnabled() || !m.isHudPositionable()) continue;
                if (mouseX >= m.getX() && mouseX <= m.getX() + m.getWidth()
                        && mouseY >= m.getY() && mouseY <= m.getY() + m.getHeight()) {
                    pushUndo(snapshot());
                    draggingModule = m;
                    dragOffsetX = mouseX - m.getX();
                    dragOffsetY = mouseY - m.getY();
                    break;
                }
            }
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        if (draggingModule != null) {
            PexlineClient.getInstance().getModuleManager().save();
        }
        draggingModule = null;
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
        if (draggingModule != null && clickedMouseButton == 0) {
            int newX = snap(mouseX - dragOffsetX);
            int newY = snap(mouseY - dragOffsetY);
            newX = Math.max(0, Math.min(width  - draggingModule.getWidth(),  newX));
            newY = Math.max(0, Math.min(height - draggingModule.getHeight(), newY));
            draggingModule.setX(newX);
            draggingModule.setY(newY);
        }
    }

    // ── Keyboard ──────────────────────────────────────────────────────────────
    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        boolean ctrl  = Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
        boolean shift = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)   || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);

        if (ctrl && shift && keyCode == Keyboard.KEY_Z) {
            // Redo
            if (!redoStack.isEmpty()) {
                undoStack.push(snapshot());
                applySnapshot(redoStack.pop());
                PexlineClient.getInstance().getModuleManager().save();
            }
            return;
        }
        if (ctrl && keyCode == Keyboard.KEY_Z) {
            // Undo
            if (!undoStack.isEmpty()) {
                redoStack.push(snapshot());
                applySnapshot(undoStack.pop());
                PexlineClient.getInstance().getModuleManager().save();
            }
            return;
        }
        if (keyCode == 1) mc.displayGuiScreen(null);
    }

    private int snap(int value) {
        return Math.round((float) value / GRID) * GRID;
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
