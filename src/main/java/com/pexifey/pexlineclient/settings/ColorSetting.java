package com.pexifey.pexlineclient.settings;

public class ColorSetting extends Setting {
    private int r, g, b, a;

    public ColorSetting(String name, String description, int r, int g, int b, int a) {
        super(name, description);
        this.r = r;
        this.g = g;
        this.b = b;
        this.a = a;
    }

    public int getR() { return r; }
    public int getG() { return g; }
    public int getB() { return b; }
    public int getA() { return a; }

    public void setR(int r) { this.r = Math.max(0, Math.min(255, r)); }
    public void setG(int g) { this.g = Math.max(0, Math.min(255, g)); }
    public void setB(int b) { this.b = Math.max(0, Math.min(255, b)); }
    public void setA(int a) { this.a = Math.max(0, Math.min(255, a)); }

    public int getRGB() {
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    @Override
    public String getValueString() {
        return String.format("rgba(%d,%d,%d,%d)", r, g, b, a);
    }
}
