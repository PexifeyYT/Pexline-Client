package com.pexifey.pexlineclient.module.modules.hud;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.boss.BossStatus;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class BossBarModule extends Module {

    public BossBarModule() {
        super("Boss Bar", "Custom boss health bar display", Category.HUD, false);
        setX(0);
        setY(10);
    }

    @Override public void onEnable()  { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onRenderOverlayPre(RenderGameOverlayEvent.Pre event) {
        if (event.type == RenderGameOverlayEvent.ElementType.BOSSHEALTH) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRenderOverlayPost(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;

        String name;
        float health;
        int time;
        try {
            name   = BossStatus.bossName;
            health = BossStatus.healthScale;
            time   = BossStatus.statusBarTime;
        } catch (Throwable t) {
            return;
        }
        if (name == null || time <= 0) return;

        ScaledResolution res = event.resolution;
        int barW = 182, barH = 5;
        int cx   = res.getScaledWidth() / 2;
        int barX = cx - barW / 2;
        int barY = 12;

        RenderUtil.drawRoundedRect(barX, barY, barW, barH, 2, 0xFF222233);
        int filledW = (int)(barW * health);
        if (filledW > 0) RenderUtil.drawGradientRect(barX, barY, filledW, barH, 0xFFBB55FF, 0xFF8800DD);
        RenderUtil.drawBorder(barX, barY, barW, barH, 1, 0xFFAA88FF);
        FontUtil.drawCenteredString(name, cx, barY - FontUtil.getFontHeight() - 2, 0xFFDDCCFF);
    }

    @Override public void onRender(ScaledResolution res) {}
    @Override public int getWidth()  { return 182; }
    @Override public int getHeight() { return 18; }
}
