package com.pexifey.pexlineclient.event;

import com.pexifey.pexlineclient.PexlineClient;
import com.pexifey.pexlineclient.gui.hudeditor.GuiHudEditor;
import com.pexifey.pexlineclient.keybind.KeybindManager;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.module.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class EventManager {

    private final Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (mc.thePlayer == null || mc.theWorld == null) return;
        ModuleManager mm = PexlineClient.getInstance().getModuleManager();
        for (Module m : mm.getModules()) {
            if (m.isEnabled()) m.onTick();
        }
    }

    @SubscribeEvent
    public void onRenderHud(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        if (mc.thePlayer == null) return;
        if (mc.currentScreen instanceof GuiHudEditor) return;
        ModuleManager mm = PexlineClient.getInstance().getModuleManager();
        for (Module m : mm.getModules()) {
            if (m.isEnabled()) m.onRender(event.resolution);
        }
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        ModuleManager mm = PexlineClient.getInstance().getModuleManager();

        // HUD editor
        if (KeybindManager.KEY_HUD_EDITOR != null && KeybindManager.KEY_HUD_EDITOR.isPressed()) {
            if (mc.currentScreen == null) mc.displayGuiScreen(new GuiHudEditor());
            return;
        }

        // Toggle Sprint keybind
        toggleIfPressed(KeybindManager.KEY_TOGGLE_SPRINT, "Toggle Sprint", mm);
        // Fullbright keybind
        toggleIfPressed(KeybindManager.KEY_FULLBRIGHT, "Fullbright", mm);
        // FPS Boost keybind
        toggleIfPressed(KeybindManager.KEY_FPS_BOOST, "FPS Boost", mm);
    }

    private void toggleIfPressed(KeyBinding kb, String moduleName, ModuleManager mm) {
        if (kb == null || !kb.isPressed()) return;
        Module m = mm.getModuleByName(moduleName);
        if (m != null) m.toggle();
    }
}
