package com.pexifey.pexlineclient.module.modules.render;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.ModeSetting;
import com.pexifey.pexlineclient.settings.SliderSetting;
import net.minecraft.client.gui.ScaledResolution;

public class TimeChangerModule extends Module {

    private final ModeSetting    timePreset = new ModeSetting  ("Time Preset", "Preset time of day",
            new String[]{"Day", "Noon", "Sunset", "Night", "Midnight", "Custom"}, 0);
    private final SliderSetting  customTime = new SliderSetting ("Custom Time", "Custom time (0-24000)", 6000, 0, 24000, 100);

    public TimeChangerModule() {
        super("Time Changer", "Change client-side time of day", Category.RENDER, false);
        addSetting(timePreset);
        addSetting(customTime);
    }

    @Override
    public void onTick() {
        if (mc.theWorld == null) return;
        long time;
        switch (timePreset.getIndex()) {
            case 0: time = 0;     break; // Dawn/Day start
            case 1: time = 6000;  break; // Noon
            case 2: time = 12000; break;
            case 3: time = 14000; break;
            case 4: time = 18000; break;
            default: time = (long) customTime.getValue(); break;
        }
        mc.theWorld.setWorldTime(time);
    }

    @Override
    public void onRender(ScaledResolution res) {}
}
