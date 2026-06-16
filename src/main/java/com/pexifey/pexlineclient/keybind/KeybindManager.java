package com.pexifey.pexlineclient.keybind;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.input.Keyboard;

public class KeybindManager {

    public static final String CATEGORY = "PexLine Client";

    public static KeyBinding KEY_HUD_EDITOR;
    public static KeyBinding KEY_ZOOM;
    public static KeyBinding KEY_TOGGLE_SPRINT;
    public static KeyBinding KEY_FULLBRIGHT;
    public static KeyBinding KEY_FPS_BOOST;

    public static void init() {
        KEY_HUD_EDITOR    = register("Open HUD Editor",  Keyboard.KEY_RSHIFT);
        KEY_ZOOM          = register("Zoom",              Keyboard.KEY_C);
        KEY_TOGGLE_SPRINT = register("Toggle Sprint",     Keyboard.KEY_NONE);
        KEY_FULLBRIGHT    = register("Fullbright",        Keyboard.KEY_NONE);
        KEY_FPS_BOOST     = register("FPS Boost",         Keyboard.KEY_NONE);
    }

    private static KeyBinding register(String displayName, int keyCode) {
        KeyBinding kb = new KeyBinding(displayName, keyCode, CATEGORY);
        ClientRegistry.registerKeyBinding(kb);
        return kb;
    }
}
