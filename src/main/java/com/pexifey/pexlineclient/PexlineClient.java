package com.pexifey.pexlineclient;

import com.pexifey.pexlineclient.event.EventManager;
import com.pexifey.pexlineclient.gui.mainmenu.GuiMainMenuCustom;
import com.pexifey.pexlineclient.keybind.KeybindManager;
import com.pexifey.pexlineclient.module.ModuleManager;
import com.pexifey.pexlineclient.util.FontUtil;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod(modid = PexlineClient.MODID, version = PexlineClient.VERSION, name = PexlineClient.NAME)
public class PexlineClient {

    public static final String MODID = "pexlineclient";
    public static final String VERSION = "1.0.0";
    public static final String NAME = "PexLine Client";

    public static final int COLOR_PRIMARY = 0xAA88FF;
    public static final int COLOR_ACCENT = 0xCC99FF;
    public static final int COLOR_DARK = 0x1A1A2E;
    public static final int COLOR_BG = 0x16213E;

    private static PexlineClient instance;
    private ModuleManager moduleManager;
    private EventManager eventManager;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        instance = this;
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        KeybindManager.init();
        eventManager = new EventManager();
        moduleManager = new ModuleManager();
        moduleManager.init();

        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(eventManager);
    }

    @EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        FontUtil.init();
    }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.gui instanceof net.minecraft.client.gui.GuiMainMenu) {
            event.gui = new GuiMainMenuCustom();
        }
    }

    public static PexlineClient getInstance() { return instance; }
    public ModuleManager getModuleManager() { return moduleManager; }
    public EventManager getEventManager() { return eventManager; }
    public static Minecraft mc() { return Minecraft.getMinecraft(); }
}
