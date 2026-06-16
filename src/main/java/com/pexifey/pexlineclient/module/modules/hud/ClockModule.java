package com.pexifey.pexlineclient.module.modules.hud;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;

import java.text.SimpleDateFormat;
import java.util.Date;

public class ClockModule extends Module {

    private final BooleanSetting use24Hour = new BooleanSetting("24-Hour Format", "Use 24 hour time", false);
    private final BooleanSetting showSeconds = new BooleanSetting("Show Seconds", "Show seconds in time", true);
    private final BooleanSetting background = new BooleanSetting("Background", "Draw background", true);

    public ClockModule() {
        super("Clock", "Displays the current real-world time", Category.HUD, false);
        addSetting(use24Hour);
        addSetting(showSeconds);
        addSetting(background);
        setX(5);
        setY(38);
    }

    @Override
    public void onRender(ScaledResolution res) {
        String pattern = use24Hour.getValue()
                ? (showSeconds.getValue() ? "HH:mm:ss" : "HH:mm")
                : (showSeconds.getValue() ? "hh:mm:ss a" : "hh:mm a");
        String time = new SimpleDateFormat(pattern).format(new Date());

        int x = getX(), y = getY();
        int w = FontUtil.getStringWidth(time) + 8;
        int h = 14;

        if (background.getValue()) RenderUtil.drawRoundedRect(x, y, w, h, 3, 0xCC000000);
        FontUtil.drawStringWithShadow(time, x + 4, y + 3, 0xFFAA88FF);
    }

    @Override
    public int getWidth() { return FontUtil.getStringWidth("12:00:00 AM") + 8; }
    @Override
    public int getHeight() { return 14; }
}
