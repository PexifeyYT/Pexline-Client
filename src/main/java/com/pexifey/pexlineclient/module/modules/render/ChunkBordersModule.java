package com.pexifey.pexlineclient.module.modules.render;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.settings.ColorSetting;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class ChunkBordersModule extends Module {

    private final ColorSetting lineColor  = new ColorSetting("Line Color", "Border line color", 170, 136, 255, 150);
    private final BooleanSetting showGrid = new BooleanSetting("Show Grid",  "Show chunk grid",   true);

    public ChunkBordersModule() {
        super("Chunk Borders", "Show chunk boundary lines", Category.RENDER, false);
        addSetting(lineColor);
        addSetting(showGrid);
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
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (mc.thePlayer == null) return;

        double px = mc.thePlayer.posX;
        double py = mc.thePlayer.posY;
        double pz = mc.thePlayer.posZ;

        int chunkX = (int) Math.floor(px / 16) * 16;
        int chunkZ = (int) Math.floor(pz / 16) * 16;

        float partialTicks = event.partialTicks;
        double renderX = mc.thePlayer.lastTickPosX + (mc.thePlayer.posX - mc.thePlayer.lastTickPosX) * partialTicks;
        double renderY = mc.thePlayer.lastTickPosY + (mc.thePlayer.posY - mc.thePlayer.lastTickPosY) * partialTicks;
        double renderZ = mc.thePlayer.lastTickPosZ + (mc.thePlayer.posZ - mc.thePlayer.lastTickPosZ) * partialTicks;

        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableTexture2D();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);

        int col = lineColor.getRGB();
        float r = ((col >> 16) & 0xFF) / 255f;
        float g = ((col >> 8)  & 0xFF) / 255f;
        float b = (col & 0xFF) / 255f;
        float a = ((col >> 24) & 0xFF) / 255f;

        GL11.glLineWidth(1.5f);
        GlStateManager.color(r, g, b, a);

        GL11.glPushMatrix();
        GL11.glTranslated(-renderX, -renderY, -renderZ);

        int range = showGrid.getValue() ? 2 : 0;
        for (int cx = chunkX - range * 16; cx <= chunkX + range * 16; cx += 16) {
            for (int cz = chunkZ - range * 16; cz <= chunkZ + range * 16; cz += 16) {
                GL11.glBegin(GL11.GL_LINE_LOOP);
                GL11.glVertex3d(cx,      0, cz);
                GL11.glVertex3d(cx + 16, 0, cz);
                GL11.glVertex3d(cx + 16, 0, cz + 16);
                GL11.glVertex3d(cx,      0, cz + 16);
                GL11.glEnd();

                GL11.glBegin(GL11.GL_LINE_LOOP);
                GL11.glVertex3d(cx,      256, cz);
                GL11.glVertex3d(cx + 16, 256, cz);
                GL11.glVertex3d(cx + 16, 256, cz + 16);
                GL11.glVertex3d(cx,      256, cz + 16);
                GL11.glEnd();

                GL11.glBegin(GL11.GL_LINES);
                GL11.glVertex3d(cx,      0,   cz);       GL11.glVertex3d(cx,      256, cz);
                GL11.glVertex3d(cx + 16, 0,   cz);       GL11.glVertex3d(cx + 16, 256, cz);
                GL11.glVertex3d(cx + 16, 0,   cz + 16);  GL11.glVertex3d(cx + 16, 256, cz + 16);
                GL11.glVertex3d(cx,      0,   cz + 16);  GL11.glVertex3d(cx,      256, cz + 16);
                GL11.glEnd();
            }
        }

        GL11.glPopMatrix();
        GL11.glLineWidth(1f);

        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    @Override
    public void onRender(ScaledResolution res) {}
}
