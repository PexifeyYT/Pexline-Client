package com.pexifey.pexlineclient.module.modules.performance;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.settings.SliderSetting;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class EntityCullingModule extends Module {

    private final SliderSetting  maxEntities    = new SliderSetting  ("Max Entities",    "Max entities to render",      64, 10, 200, 10);
    private final SliderSetting  cullDistance   = new SliderSetting  ("Cull Distance",   "Skip entities beyond range",  64, 16, 128, 8);
    private final BooleanSetting cullInvisible  = new BooleanSetting ("Cull Invisible",  "Skip invisible entities",     true);

    public EntityCullingModule() {
        super("Entity Culling", "Skip rendering distant/excess entities", Category.PERFORMANCE, false);
        addSetting(maxEntities);
        addSetting(cullDistance);
        addSetting(cullInvisible);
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
    public void onRenderLiving(RenderLivingEvent.Pre event) {
        if (mc.thePlayer == null) return;
        Entity entity = event.entity;

        if (cullInvisible.getValue() && entity.isInvisible()) {
            event.setCanceled(true);
            return;
        }

        double distSq = mc.thePlayer.getDistanceSqToEntity(entity);
        double maxDist = cullDistance.getValue();
        if (distSq > maxDist * maxDist) {
            event.setCanceled(true);
        }
    }

    @Override
    public void onRender(ScaledResolution res) {}
}
