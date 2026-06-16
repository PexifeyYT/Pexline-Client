package com.pexifey.pexlineclient.module.modules.render;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;

public class ToggleSprintModule extends Module {

    private final BooleanSetting showIndicator = new BooleanSetting("Show Indicator", "Show sprint state on HUD", true);

    public ToggleSprintModule() {
        super("Toggle Sprint", "Hold sprint automatically", Category.GAMEPLAY, false);
        addSetting(showIndicator);
        setX(5);
        setY(120);
    }

    @Override
    public void onTick() {
        if (mc.thePlayer == null) return;
        if (mc.thePlayer.movementInput.moveForward > 0f) {
            mc.thePlayer.setSprinting(true);
        }
    }

    @Override
    public void onRender(ScaledResolution res) {
        if (!showIndicator.getValue()) return;
        if (mc.thePlayer == null) return;

        String text = mc.thePlayer.isSprinting() ? "Sprint: ON" : "Sprint: OFF";
        int w = FontUtil.getStringWidth(text) + 8;
        int h = 14;
        int x = getX(), y = getY();

        RenderUtil.drawRoundedRect(x, y, w, h, 3, 0xCC000000);
        RenderUtil.drawBorder(x, y, w, h, 1, 0xFFAA88FF);
        FontUtil.drawStringWithShadow(text, x + 4, y + 3, 0xFF88FF88);
    }

    @Override
    public boolean isHudPositionable() { return showIndicator.getValue(); }

    @Override
    public int getWidth() { return FontUtil.getStringWidth("Sprint: ON") + 8; }

    @Override
    public int getHeight() { return 14; }
}
