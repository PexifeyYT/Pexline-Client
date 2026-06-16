package com.pexifey.pexlineclient.module.modules.hud;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.settings.ColorSetting;
import com.pexifey.pexlineclient.util.ColorUtil;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Mouse;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

public class CPSModule extends Module {

    private final BooleanSetting showLabel = new BooleanSetting("Show Label", "Show 'CPS' label", true);
    private final BooleanSetting showBoth = new BooleanSetting("Show Both Buttons", "Show left and right CPS", true);
    private final BooleanSetting background = new BooleanSetting("Background", "Draw background", true);
    private final ColorSetting color = new ColorSetting("Color", "Text color", 170, 136, 255, 255);

    private final Deque<Long> leftClicks = new ArrayDeque<>();
    private final Deque<Long> rightClicks = new ArrayDeque<>();

    public CPSModule() {
        super("CPS", "Clicks per second counter", Category.HUD, true);
        addSetting(showLabel);
        addSetting(showBoth);
        addSetting(background);
        addSetting(color);
        setX(5);
        setY(121); // below FPS
    }

    @Override
    public void onEnable() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
    }

    @SubscribeEvent
    public void onMouseInput(InputEvent.MouseInputEvent event) {
        long now = System.currentTimeMillis();
        if (Mouse.getEventButtonState()) {
            int btn = Mouse.getEventButton();
            if (btn == 0) leftClicks.add(now);
            else if (btn == 1) rightClicks.add(now);
        }
    }

    private int countClicks(Deque<Long> clicks) {
        long now = System.currentTimeMillis();
        Iterator<Long> it = clicks.iterator();
        while (it.hasNext()) {
            if (now - it.next() > 1000) it.remove();
            else break;
        }
        return clicks.size();
    }

    @Override
    public void onRender(ScaledResolution res) {
        int lCps = countClicks(leftClicks);
        int rCps = countClicks(rightClicks);

        String text;
        if (showBoth.getValue()) {
            text = (showLabel.getValue() ? "CPS " : "") + lCps + " | " + rCps;
        } else {
            text = (showLabel.getValue() ? "CPS " : "") + lCps;
        }

        int w = FontUtil.getStringWidth(text) + 8;
        int h = 14;
        int x = getX(), y = getY();

        if (background.getValue()) {
            RenderUtil.drawRoundedRect(x, y, w, h, 3, 0xCC000000);
            RenderUtil.drawBorder(x, y, w, h, 1, color.getRGB());
        }

        int textColor = color.getRGB();
        FontUtil.drawStringWithShadow(text, x + 4, y + 3, textColor);
        setRenderedSize(w, h);
    }

    @Override
    public int getWidth() {
        String text = (showLabel.getValue() ? "CPS " : "") + "0 | 0";
        return FontUtil.getStringWidth(text) + 8;
    }

    @Override
    public int getHeight() { return 14; }
}
