package com.pexifey.pexlineclient.module;

import com.pexifey.pexlineclient.settings.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {

    protected final Minecraft mc = Minecraft.getMinecraft();

    private final String name;
    private final String description;
    private final Category category;
    private boolean enabled;
    private int keybind;

    private int x;
    private int y;
    private int cachedWidth  = -1;
    private int cachedHeight = -1;

    private final List<Setting> settings = new ArrayList<>();

    public Module(String name, String description, Category category, boolean defaultEnabled) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = defaultEnabled;
        this.x = 5;
        this.y = 5;
        this.keybind = 0;
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
    public void onRender(ScaledResolution res) {}

    public void toggle() {
        enabled = !enabled;
        if (enabled) onEnable();
        else onDisable();
        // Persist immediately
        try {
            com.pexifey.pexlineclient.PexlineClient.getInstance().getModuleManager().save();
        } catch (Exception ignored) {}
    }

    protected void addSetting(Setting setting) {
        settings.add(setting);
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public int getKeybind() { return keybind; }
    public void setKeybind(int keybind) { this.keybind = keybind; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public List<Setting> getSettings() { return settings; }

    public int getWidth()  { return cachedWidth  > 0 ? cachedWidth  : 80; }
    public int getHeight() { return cachedHeight > 0 ? cachedHeight : 14; }

    protected void setRenderedSize(int w, int h) { cachedWidth = w; cachedHeight = h; }

    /** Whether this module should appear as a draggable element in the HUD Editor. */
    public boolean isHudPositionable() { return category == Category.HUD; }
}
