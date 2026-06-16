package com.pexifey.pexlineclient.module;

import com.pexifey.pexlineclient.config.ConfigManager;
import com.pexifey.pexlineclient.module.modules.hud.*;
import com.pexifey.pexlineclient.module.modules.render.*;
import com.pexifey.pexlineclient.module.modules.performance.*;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {

    private final List<Module> modules = new ArrayList<>();

    public void init() {
        // HUD modules
        register(new CPSModule());
        register(new FPSModule());
        register(new KeystrokesModule());
        register(new CoordinatesModule());
        register(new ClockModule());
        register(new DirectionModule());
        register(new PingModule());
        register(new ArmorStatusModule());
        register(new PotionEffectsModule());
        register(new ComboCounterModule());
        register(new SpeedModule());
        register(new UptimeModule());
        register(new ScoreboardModule());
        register(new BossBarModule());
        register(new ReachDisplayModule());
        register(new ItemCounterModule());

        // Render modules
        register(new CustomCrosshairModule());
        register(new FOVChangerModule());
        register(new ChunkBordersModule());
        register(new WeatherChangerModule());
        register(new TimeChangerModule());
        register(new FullbrightModule());

        // Gameplay modules
        register(new ZoomModule());
        register(new ToggleSprintModule());

        // Performance modules
        register(new FPSBoostModule());
        register(new EntityCullingModule());

        // Fire onEnable for all modules that are enabled by default, before config overrides
        for (Module m : modules) {
            if (m.isEnabled()) m.onEnable();
        }
        ConfigManager.load(this);
    }

    public void save() {
        ConfigManager.save(this);
    }

    private void register(Module module) {
        modules.add(module);
    }

    public List<Module> getModules() { return modules; }

    public List<Module> getModulesByCategory(Category category) {
        List<Module> result = new ArrayList<>();
        for (Module m : modules) {
            if (m.getCategory() == category) result.add(m);
        }
        return result;
    }

    public Module getModuleByName(String name) {
        for (Module m : modules) {
            if (m.getName().equalsIgnoreCase(name)) return m;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getModule(Class<T> clazz) {
        for (Module m : modules) {
            if (m.getClass() == clazz) return (T) m;
        }
        return null;
    }
}
