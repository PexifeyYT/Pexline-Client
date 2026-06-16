package com.pexifey.pexlineclient.module.modules.hud;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.settings.ColorSetting;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;

public class UptimeModule extends Module {

    private final BooleanSetting showLabel  = new BooleanSetting("Show Label",  "Show 'Uptime' label", true);
    private final BooleanSetting background = new BooleanSetting("Background",  "Draw background",     true);
    private final ColorSetting   color      = new ColorSetting  ("Color",       "Text color", 170, 136, 255, 255);

    private final long startTime = System.currentTimeMillis();

    public UptimeModule() {
        super("Uptime", "Shows how long the client has been running", Category.HUD, false);
        addSetting(showLabel);
        addSetting(background);
        addSetting(color);
        setX(5);
        setY(120);
    }

    @Override
    public void onRender(ScaledResolution res) {
        long elapsed = System.currentTimeMillis() - startTime;
        long totalSecs = elapsed / 1000;
        long hours   = totalSecs / 3600;
        long minutes = (totalSecs % 3600) / 60;
        long seconds = totalSecs % 60;

        String timeStr = String.format("%02d:%02d:%02d", hours, minutes, seconds);
        String text    = (showLabel.getValue() ? "Uptime: " : "") + timeStr;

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
        return FontUtil.getStringWidth((showLabel.getValue() ? "Uptime: " : "") + "00:00:00") + 8;
    }

    @Override
    public int getHeight() { return 14; }
}
