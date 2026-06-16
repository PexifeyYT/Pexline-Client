package com.pexifey.pexlineclient.module.modules.render;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.ModeSetting;
import net.minecraft.client.gui.ScaledResolution;

public class WeatherChangerModule extends Module {

    private final ModeSetting weather = new ModeSetting("Weather", "Force weather type",
            new String[]{"Clear", "Rain", "Thunder"}, 0);

    public WeatherChangerModule() {
        super("Weather Changer", "Force a weather state client-side", Category.RENDER, false);
        addSetting(weather);
    }

    @Override
    public void onTick() {
        if (mc.theWorld == null) return;
        switch (weather.getIndex()) {
            case 0:
                mc.theWorld.setRainStrength(0f);
                mc.theWorld.setThunderStrength(0f);
                break;
            case 1:
                mc.theWorld.setRainStrength(1f);
                mc.theWorld.setThunderStrength(0f);
                break;
            case 2:
                mc.theWorld.setRainStrength(1f);
                mc.theWorld.setThunderStrength(1f);
                break;
        }
    }

    @Override
    public void onRender(ScaledResolution res) {}
}
