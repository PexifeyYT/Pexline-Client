package com.pexifey.pexlineclient.module.modules.render;

import com.pexifey.pexlineclient.keybind.KeybindManager;
import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.settings.SliderSetting;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

public class ZoomModule extends Module {

    private final SliderSetting zoomFov       = new SliderSetting("Zoom FOV",        "FOV when zoomed",            10, 1, 30, 1);
    private final SliderSetting zoomSpeed     = new SliderSetting("Smooth Speed",     "Smooth zoom transition",     0.3, 0.05, 1.0, 0.05);
    private final BooleanSetting smoothCamera = new BooleanSetting("Smooth Camera",   "Enable smooth camera",       true);
    private final BooleanSetting scrollZoom   = new BooleanSetting("Scroll to Zoom",  "Scroll wheel adjusts zoom",  true);

    private boolean zooming = false;
    private float currentFov = 70f;
    private float targetFov  = 70f;
    private float savedFov   = 70f;

    public ZoomModule() {
        super("Zoom", "Zoom in like a spyglass", Category.GAMEPLAY, false);
        addSetting(zoomFov);
        addSetting(zoomSpeed);
        addSetting(smoothCamera);
        addSetting(scrollZoom);
    }

    @Override
    public void onEnable() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        if (zooming) {
            zooming = false;
            mc.gameSettings.fovSetting = savedFov;
        }
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        int zoomKey = KeybindManager.KEY_ZOOM != null ? KeybindManager.KEY_ZOOM.getKeyCode() : Keyboard.KEY_C;
        if (Keyboard.getEventKey() == zoomKey) {
            if (Keyboard.getEventKeyState()) {
                if (!zooming) {
                    savedFov = mc.gameSettings.fovSetting;
                }
                zooming = true;
                targetFov = (float) zoomFov.getValue();
            } else {
                zooming = false;
                targetFov = savedFov;
            }
        }
    }

    @Override
    public void onTick() {
        float speed = (float) zoomSpeed.getValue();
        currentFov += (targetFov - currentFov) * speed;
        if (zooming || Math.abs(currentFov - savedFov) > 0.1f) {
            mc.gameSettings.fovSetting = currentFov;
        }
    }

    @Override
    public void onRender(ScaledResolution res) {}
}
