package com.pexifey.pexlineclient.module.modules.performance;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.settings.ModeSetting;
import net.minecraft.client.gui.ScaledResolution;

public class FPSBoostModule extends Module {

    private final ModeSetting    level          = new ModeSetting  ("Boost Level",      "Performance optimization level",
            new String[]{"Low", "Medium", "High", "Max"}, 1);
    private final BooleanSetting disableParticles = new BooleanSetting("Disable Particles", "Remove all particles",          false);
    private final BooleanSetting disableSky      = new BooleanSetting("Disable Sky",       "Hide sky rendering",            false);
    private final BooleanSetting fastMath        = new BooleanSetting("Fast Render",        "Optimize render pipeline",      true);

    private int savedParticles = -1;
    private int savedClouds    = -1;

    public FPSBoostModule() {
        super("FPS Boost", "Optimize performance for max FPS", Category.PERFORMANCE, false);
        addSetting(level);
        addSetting(disableParticles);
        addSetting(disableSky);
        addSetting(fastMath);
    }

    @Override
    public void onEnable() {
        savedParticles = mc.gameSettings.particleSetting;
        savedClouds = mc.gameSettings.clouds;
        applySettings();
    }

    @Override
    public void onDisable() {
        if (savedParticles >= 0) mc.gameSettings.particleSetting = savedParticles;
        if (savedClouds    >= 0) mc.gameSettings.clouds           = savedClouds;
    }

    private void applySettings() {
        if (disableParticles.getValue()) {
            mc.gameSettings.particleSetting = 2;
        }
        int lvl = level.getIndex();
        if (lvl >= 2) {
            mc.gameSettings.clouds = 0;
        }
        if (lvl >= 3) {
            mc.gameSettings.particleSetting = 2;
        }
    }

    @Override
    public void onTick() {
        // Only apply on setting changes, not every tick, to avoid fighting user preferences
    }

    @Override
    public void onRender(ScaledResolution res) {}
}
