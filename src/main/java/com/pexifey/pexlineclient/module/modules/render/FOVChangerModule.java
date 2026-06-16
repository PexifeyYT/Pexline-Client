package com.pexifey.pexlineclient.module.modules.render;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.SliderSetting;
import net.minecraft.client.gui.ScaledResolution;

public class FOVChangerModule extends Module {

    private final SliderSetting fov = new SliderSetting("FOV", "Custom field of view", 90, 30, 130, 1);

    private float savedFov = 70f;

    public FOVChangerModule() {
        super("FOV Changer", "Override your field of view", Category.RENDER, false);
        addSetting(fov);
    }

    @Override
    public void onEnable() {
        savedFov = mc.gameSettings.fovSetting;
        mc.gameSettings.fovSetting = (float) fov.getValue();
    }

    @Override
    public void onDisable() {
        mc.gameSettings.fovSetting = savedFov;
    }

    @Override
    public void onTick() {
        mc.gameSettings.fovSetting = (float) fov.getValue();
    }

    @Override
    public void onRender(ScaledResolution res) {}
}
