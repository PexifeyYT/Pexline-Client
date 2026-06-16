package com.pexifey.pexlineclient.module.modules.hud;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.settings.ColorSetting;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.MovingObjectPosition;
import org.lwjgl.input.Mouse;

public class ComboCounterModule extends Module {

    private final BooleanSetting showLabel  = new BooleanSetting("Show Label",  "Show 'Combo' label", true);
    private final BooleanSetting background = new BooleanSetting("Background",  "Draw background",    true);
    private final ColorSetting   color      = new ColorSetting  ("Color",       "Text color", 170, 136, 255, 255);

    private int combo = 0;
    private boolean wasHurt = false;
    private boolean wasAttacking = false;

    public ComboCounterModule() {
        super("Combo Counter", "Tracks consecutive hits", Category.HUD, false);
        addSetting(showLabel);
        addSetting(background);
        addSetting(color);
        setX(5);
        setY(80);
    }

    @Override
    public void onTick() {
        if (mc.thePlayer == null) return;

        // Detect player taking damage -> reset combo
        boolean isHurt = mc.thePlayer.hurtTime > 0;
        if (isHurt && !wasHurt) {
            combo = 0;
        }
        wasHurt = isHurt;

        // Detect left-click attack on entity (only when no GUI is open)
        boolean isAttacking = Mouse.isButtonDown(0);
        if (isAttacking && !wasAttacking && mc.currentScreen == null) {
            MovingObjectPosition mop = mc.objectMouseOver;
            if (mop != null && mop.entityHit != null) {
                combo++;
            }
        }
        wasAttacking = isAttacking;
    }

    @Override
    public void onRender(ScaledResolution res) {
        String text = (showLabel.getValue() ? "Combo: " : "") + combo + " ❖";
        int x = getX();
        int y = getY();
        int w = FontUtil.getStringWidth(text) + 8;
        int h = 14;

        if (background.getValue()) {
            RenderUtil.drawRoundedRect(x, y, w, h, 3, 0xCC000000);
            RenderUtil.drawBorder(x, y, w, h, 1, color.getRGB());
        }

        FontUtil.drawStringWithShadow(text, x + 4, y + 3, color.getRGB());
    }

    @Override
    public int getWidth() {
        return FontUtil.getStringWidth((showLabel.getValue() ? "Combo: " : "") + "00 ❖") + 8;
    }

    @Override
    public int getHeight() { return 14; }
}
