package com.pexifey.pexlineclient.config;

import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.module.ModuleManager;
import com.pexifey.pexlineclient.settings.*;
import net.minecraft.client.Minecraft;

import java.io.*;
import java.util.Properties;

public class ConfigManager {

    private static File getConfigFile() {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "pexlineclient");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, "modules.properties");
    }

    public static void save(ModuleManager mm) {
        Properties props = new Properties();
        for (Module m : mm.getModules()) {
            String mk = sanitize(m.getName());
            props.setProperty(mk + ".enabled", String.valueOf(m.isEnabled()));
            props.setProperty(mk + ".x", String.valueOf(m.getX()));
            props.setProperty(mk + ".y", String.valueOf(m.getY()));

            for (Setting s : m.getSettings()) {
                String sk = mk + "." + sanitize(s.getName());
                if (s instanceof BooleanSetting) {
                    props.setProperty(sk, String.valueOf(((BooleanSetting) s).getValue()));
                } else if (s instanceof SliderSetting) {
                    props.setProperty(sk, String.valueOf(((SliderSetting) s).getValue()));
                } else if (s instanceof ModeSetting) {
                    props.setProperty(sk, String.valueOf(((ModeSetting) s).getIndex()));
                } else if (s instanceof ColorSetting) {
                    ColorSetting cs = (ColorSetting) s;
                    props.setProperty(sk, cs.getR() + "," + cs.getG() + "," + cs.getB() + "," + cs.getA());
                }
            }
        }
        try (OutputStream out = new FileOutputStream(getConfigFile())) {
            props.store(out, "PexLine Client module config");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void load(ModuleManager mm) {
        File f = getConfigFile();
        if (!f.exists()) return;
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(f)) {
            props.load(in);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        for (Module m : mm.getModules()) {
            String mk = sanitize(m.getName());

            String enabled = props.getProperty(mk + ".enabled");
            if (enabled != null) {
                boolean shouldEnable = Boolean.parseBoolean(enabled);
                boolean wasEnabled = m.isEnabled();
                if (wasEnabled != shouldEnable) {
                    m.setEnabled(shouldEnable);
                    if (shouldEnable) m.onEnable(); else m.onDisable();
                }
            }
            trySetInt(props, mk + ".x", m::setX);
            trySetInt(props, mk + ".y", m::setY);

            for (Setting s : m.getSettings()) {
                String sk = mk + "." + sanitize(s.getName());
                String val = props.getProperty(sk);
                if (val == null) continue;
                try {
                    if (s instanceof BooleanSetting) {
                        ((BooleanSetting) s).setValue(Boolean.parseBoolean(val));
                    } else if (s instanceof SliderSetting) {
                        ((SliderSetting) s).setValue(Double.parseDouble(val));
                    } else if (s instanceof ModeSetting) {
                        ((ModeSetting) s).setIndex(Integer.parseInt(val));
                    } else if (s instanceof ColorSetting) {
                        String[] parts = val.split(",");
                        if (parts.length == 4) {
                            ColorSetting cs = (ColorSetting) s;
                            cs.setR(Integer.parseInt(parts[0].trim()));
                            cs.setG(Integer.parseInt(parts[1].trim()));
                            cs.setB(Integer.parseInt(parts[2].trim()));
                            cs.setA(Integer.parseInt(parts[3].trim()));
                        }
                    }
                } catch (Exception ignored) {}
            }
        }
    }

    private static void trySetInt(Properties props, String key, java.util.function.IntConsumer setter) {
        String v = props.getProperty(key);
        if (v != null) { try { setter.accept(Integer.parseInt(v)); } catch (NumberFormatException ignored) {} }
    }

    private static String sanitize(String name) {
        return name.replaceAll("[^a-zA-Z0-9]", "_").toLowerCase();
    }
}
