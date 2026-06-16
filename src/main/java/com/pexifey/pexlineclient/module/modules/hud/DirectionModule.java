package com.pexifey.pexlineclient.module.modules.hud;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;

public class DirectionModule extends Module {

    private final BooleanSetting showDegrees = new BooleanSetting("Show Degrees", "Show yaw degrees", true);
    private final BooleanSetting background = new BooleanSetting("Background", "Draw background", true);

    public DirectionModule() {
        super("Direction", "Shows which direction you are facing", Category.HUD, false);
        addSetting(showDegrees);
        addSetting(background);
        setX(100);
        setY(5);
    }

    @Override
    public void onRender(ScaledResolution res) {
        if (mc.thePlayer == null) return;

        float yaw = mc.thePlayer.rotationYaw % 360;
        if (yaw < 0) yaw += 360;

        String dir = getDirection(yaw);
        String text = dir + (showDegrees.getValue() ? " " + (int)yaw + "°" : "");

        int x = getX(), y = getY();
        int w = FontUtil.getStringWidth(text) + 8;

        if (background.getValue()) RenderUtil.drawRoundedRect(x, y, w, 14, 3, 0xCC000000);
        FontUtil.drawStringWithShadow(text, x + 4, y + 3, 0xFFAA88FF);
    }

    private String getDirection(float yaw) {
        if (yaw < 22.5 || yaw >= 337.5) return "S";
        if (yaw < 67.5)  return "SW";
        if (yaw < 112.5) return "W";
        if (yaw < 157.5) return "NW";
        if (yaw < 202.5) return "N";
        if (yaw < 247.5) return "NE";
        if (yaw < 292.5) return "E";
        return "SE";
    }

    @Override
    public int getWidth() { return 70; }
    @Override
    public int getHeight() { return 14; }
}
