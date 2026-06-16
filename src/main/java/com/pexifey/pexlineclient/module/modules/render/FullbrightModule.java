package com.pexifey.pexlineclient.module.modules.render;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.SliderSetting;
import net.minecraft.client.gui.ScaledResolution;

public class FullbrightModule extends Module {

    private final SliderSetting gamma = new SliderSetting("Gamma", "Brightness level", 100, 100, 1000, 50);

    private float savedGamma = 1.0f;

    public FullbrightModule() {
        super("Fullbright", "Max brightness - see in the dark", Category.RENDER, false);
        addSetting(gamma);
    }

    @Override
    public void onEnable() {
        savedGamma = mc.gameSettings.gammaSetting;
    }

    @Override
    public void onDisable() {
        mc.gameSettings.gammaSetting = savedGamma;
    }

    @Override
    public void onTick() {
        mc.gameSettings.gammaSetting = (float) gamma.getValue();
    }

    @Override
    public void onRender(ScaledResolution res) {}
}
