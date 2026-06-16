package com.pexifey.pexlineclient.module.modules.hud;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.settings.ColorSetting;
import com.pexifey.pexlineclient.settings.ModeSetting;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;

public class SpeedModule extends Module {

    private final ModeSetting  unit       = new ModeSetting ("Unit",       "Speed unit",      new String[]{"BPS", "KPH", "MPH"}, 0);
    private final BooleanSetting showLabel  = new BooleanSetting("Show Label",  "Show speed label", true);
    private final BooleanSetting background = new BooleanSetting("Background",  "Draw background",  true);
    private final ColorSetting   color      = new ColorSetting  ("Color",       "Text color", 170, 136, 255, 255);

    public SpeedModule() {
        super("Speed", "Shows movement speed", Category.HUD, false);
        addSetting(unit);
        addSetting(showLabel);
        addSetting(background);
        addSetting(color);
        setX(5);
        setY(100);
    }

    @Override
    public void onRender(ScaledResolution res) {
        if (mc.thePlayer == null) return;

        double mx = mc.thePlayer.motionX;
        double mz = mc.thePlayer.motionZ;
        double bps = Math.sqrt(mx * mx + mz * mz) * 20.0; // blocks per second

        double displaySpeed;
        String unitLabel;
        switch (unit.getIndex()) {
            case 1:
                // KPH: 1 block = 1 meter, so BPS * 3.6
                displaySpeed = bps * 3.6;
                unitLabel = "kph";
                break;
            case 2:
                // MPH: BPS * 2.237
                displaySpeed = bps * 2.237;
                unitLabel = "mph";
                break;
            default:
                displaySpeed = bps;
                unitLabel = "bps";
                break;
        }

        String text = (showLabel.getValue() ? "Speed: " : "") + String.format("%.1f", displaySpeed) + " " + unitLabel;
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
        return FontUtil.getStringWidth((showLabel.getValue() ? "Speed: " : "") + "00.0 bps") + 8;
    }

    @Override
    public int getHeight() { return 14; }
}
