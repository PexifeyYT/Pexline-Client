package com.pexifey.pexlineclient.module.modules.hud;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.settings.ColorSetting;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.Entity;
import net.minecraft.util.MovingObjectPosition;

public class ReachDisplayModule extends Module {

    private final BooleanSetting showLabel  = new BooleanSetting("Show Label",  "Show 'Reach' label", true);
    private final BooleanSetting background = new BooleanSetting("Background",  "Draw background",    true);
    private final ColorSetting   color      = new ColorSetting  ("Color",       "Text color", 170, 136, 255, 255);

    private double lastReach = 0.0;

    public ReachDisplayModule() {
        super("Reach Display", "Shows reach distance to targeted entity", Category.HUD, false);
        addSetting(showLabel);
        addSetting(background);
        addSetting(color);
        setX(5);
        setY(180);
    }

    @Override
    public void onTick() {
        if (mc.thePlayer == null) return;
        MovingObjectPosition mop = mc.objectMouseOver;
        if (mop != null && mop.entityHit != null) {
            Entity e = mop.entityHit;
            double eyeY = mc.thePlayer.posY + mc.thePlayer.getEyeHeight();
            double dx = mc.thePlayer.posX - e.posX;
            double dy = eyeY - (e.posY + e.height / 2.0);
            double dz = mc.thePlayer.posZ - e.posZ;
            lastReach = Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
    }

    @Override
    public void onRender(ScaledResolution res) {
        String text = (showLabel.getValue() ? "Reach: " : "") + String.format("%.2fb", lastReach);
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
        return FontUtil.getStringWidth((showLabel.getValue() ? "Reach: " : "") + "0.00b") + 8;
    }

    @Override
    public int getHeight() { return 14; }
}
