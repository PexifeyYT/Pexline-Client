package com.pexifey.pexlineclient.module.modules.hud;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.settings.ColorSetting;
import com.pexifey.pexlineclient.settings.ModeSetting;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

public class FPSModule extends Module {

    private final BooleanSetting showLabel = new BooleanSetting("Show Label", "Show 'FPS' label", true);
    private final BooleanSetting background = new BooleanSetting("Background", "Draw background", true);
    private final ModeSetting colorMode = new ModeSetting("Color Mode", "How to color the FPS text",
            new String[]{"Static", "Dynamic", "Rainbow"}, 1);
    private final ColorSetting staticColor = new ColorSetting("Color", "Static text color", 170, 136, 255, 255);

    public FPSModule() {
        super("FPS", "Frames per second counter", Category.HUD, true);
        addSetting(showLabel);
        addSetting(background);
        addSetting(colorMode);
        addSetting(staticColor);
        setX(5);
        setY(103); // below keystrokes (5 + 4*22 + 4*2 + 4 gap)
    }

    @Override
    public void onRender(ScaledResolution res) {
        int fps = Minecraft.getDebugFPS();
        String text = (showLabel.getValue() ? "FPS " : "") + fps;

        int x = getX(), y = getY();
        int w = FontUtil.getStringWidth(text) + 8;
        int h = 14;

        if (background.getValue()) {
            RenderUtil.drawRoundedRect(x, y, w, h, 3, 0xCC000000);
        }

        int col = getColor(fps);
        FontUtil.drawStringWithShadow(text, x + 4, y + 3, col);
        setRenderedSize(w, h);
    }

    private int getColor(int fps) {
        switch (colorMode.getValue()) {
            case "Dynamic":
                if (fps >= 100) return 0xFF55FF55;
                if (fps >= 60)  return 0xFFFFFF55;
                return 0xFFFF5555;
            case "Rainbow":
                return com.pexifey.pexlineclient.util.ColorUtil.rainbow(0);
            default:
                return staticColor.getRGB();
        }
    }

    @Override
    public int getWidth() { return FontUtil.getStringWidth("FPS 000") + 8; }
    @Override
    public int getHeight() { return 14; }
}
