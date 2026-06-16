package com.pexifey.pexlineclient.module.modules.hud;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.settings.ColorSetting;
import com.pexifey.pexlineclient.util.ColorUtil;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

public class KeystrokesModule extends Module {

    private final BooleanSetting showMouseButtons = new BooleanSetting("Show Mouse Buttons", "Show LMB/RMB", true);
    private final BooleanSetting showSpace = new BooleanSetting("Show Space", "Show spacebar key", true);
    private final ColorSetting activeColor = new ColorSetting("Active Color", "Color when key pressed", 170, 136, 255, 200);
    private final ColorSetting inactiveColor = new ColorSetting("Inactive Color", "Color when key not pressed", 0, 0, 0, 150);

    private static final int KEY_W = 0, KEY_A = 1, KEY_S = 2, KEY_D = 3;
    private final long[] pressTime = new long[6];
    private final float[] alpha = new float[6];

    public KeystrokesModule() {
        super("Keystrokes", "Displays your WASD key presses", Category.HUD, true);
        addSetting(showMouseButtons);
        addSetting(showSpace);
        addSetting(activeColor);
        addSetting(inactiveColor);
        setX(5);
        setY(5);
    }

    @Override
    public void onRender(ScaledResolution res) {
        int x = getX(), y = getY();
        int size = 20;
        int gap = 2;

        boolean w = isKeyDown(mc.gameSettings.keyBindForward);
        boolean a = isKeyDown(mc.gameSettings.keyBindLeft);
        boolean s = isKeyDown(mc.gameSettings.keyBindBack);
        boolean d = isKeyDown(mc.gameSettings.keyBindRight);
        boolean space = isKeyDown(mc.gameSettings.keyBindJump);
        boolean lmb = org.lwjgl.input.Mouse.isButtonDown(0);
        boolean rmb = org.lwjgl.input.Mouse.isButtonDown(1);

        // W key
        drawKey(x + size + gap, y, size, size, "W", w);
        // A S D row
        drawKey(x, y + size + gap, size, size, "A", a);
        drawKey(x + size + gap, y + size + gap, size, size, "S", s);
        drawKey(x + (size + gap) * 2, y + size + gap, size, size, "D", d);
        // Space bar
        if (showSpace.getValue()) {
            drawKey(x, y + (size + gap) * 2, size * 3 + gap * 2, size, "SPACE", space);
        }
        // Mouse buttons
        if (showMouseButtons.getValue()) {
            int mouseY = showSpace.getValue() ? y + (size + gap) * 3 : y + (size + gap) * 2;
            drawKey(x, mouseY, (size * 3 + gap * 2) / 2 - gap / 2, size, "LMB", lmb);
            drawKey(x + (size * 3 + gap * 2) / 2 + gap / 2, mouseY, (size * 3 + gap * 2) / 2 - gap / 2, size, "RMB", rmb);
        }
        setRenderedSize(getWidth(), getHeight());
    }

    private void drawKey(int x, int y, int w, int h, String label, boolean pressed) {
        int bg = pressed ? activeColor.getRGB() : inactiveColor.getRGB();
        RenderUtil.drawRoundedRect(x, y, w, h, 3, bg);
        RenderUtil.drawBorder(x, y, w, h, 1, pressed ? 0xFFAA88FF : 0xFF444466);
        int textX = x + w / 2 - FontUtil.getStringWidth(label) / 2;
        int textY = y + h / 2 - FontUtil.getFontHeight() / 2;
        FontUtil.drawStringWithShadow(label, textX, textY, pressed ? 0xFFFFFFFF : 0xFFAAAAAA);
    }

    private boolean isKeyDown(KeyBinding kb) {
        return Keyboard.isKeyDown(kb.getKeyCode());
    }

    @Override
    public int getWidth() { return 20 * 3 + 2 * 2; }
    @Override
    public int getHeight() {
        int rows = 3;
        if (showSpace.getValue()) rows++;
        if (showMouseButtons.getValue()) rows++;
        return rows * 20 + (rows - 1) * 2;
    }
}
