package com.pexifey.pexlineclient.module.modules.hud;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.settings.ModeSetting;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;

public class CoordinatesModule extends Module {

    private final BooleanSetting showLabel = new BooleanSetting("Show Label", "Show X/Y/Z label", true);
    private final BooleanSetting background = new BooleanSetting("Background", "Draw background", true);
    private final ModeSetting layout = new ModeSetting("Layout", "Display layout",
            new String[]{"Horizontal", "Vertical"}, 1);

    public CoordinatesModule() {
        super("Coordinates", "Shows your current X Y Z position", Category.HUD, false);
        addSetting(showLabel);
        addSetting(background);
        addSetting(layout);
        setX(5);
        setY(20);
    }

    @Override
    public void onRender(ScaledResolution res) {
        if (mc.thePlayer == null) return;

        EntityPlayer p = mc.thePlayer;
        int x = (int) Math.floor(p.posX);
        int y = (int) Math.floor(p.posY);
        int z = (int) Math.floor(p.posZ);

        int bx = getX(), by = getY();

        if (layout.getValue().equals("Vertical")) {
            String xStr = (showLabel.getValue() ? "§bX§r " : "") + x;
            String yStr = (showLabel.getValue() ? "§aY§r " : "") + y;
            String zStr = (showLabel.getValue() ? "§cZ§r " : "") + z;

            int w = Math.max(FontUtil.getStringWidth(xStr), Math.max(FontUtil.getStringWidth(yStr), FontUtil.getStringWidth(zStr))) + 8;
            int h = FontUtil.getFontHeight() * 3 + 6;

            if (background.getValue()) RenderUtil.drawRoundedRect(bx, by, w, h, 3, 0xCC000000);

            FontUtil.drawStringWithShadow(xStr, bx + 4, by + 2, 0xFFFFFFFF);
            FontUtil.drawStringWithShadow(yStr, bx + 4, by + 2 + FontUtil.getFontHeight() + 1, 0xFFFFFFFF);
            FontUtil.drawStringWithShadow(zStr, bx + 4, by + 2 + (FontUtil.getFontHeight() + 1) * 2, 0xFFFFFFFF);
        } else {
            String text = (showLabel.getValue() ? "XYZ " : "") + x + " / " + y + " / " + z;
            int w = FontUtil.getStringWidth(text) + 8;
            int h = 14;
            if (background.getValue()) RenderUtil.drawRoundedRect(bx, by, w, h, 3, 0xCC000000);
            FontUtil.drawStringWithShadow(text, bx + 4, by + 3, 0xFFFFFFFF);
        }
    }

    @Override
    public int getWidth() { return 100; }
    @Override
    public int getHeight() { return layout.getValue().equals("Vertical") ? 38 : 14; }
}
