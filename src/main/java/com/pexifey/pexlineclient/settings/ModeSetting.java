package com.pexifey.pexlineclient.settings;

public class ModeSetting extends Setting {
    private final String[] modes;
    private int index;

    public ModeSetting(String name, String description, String[] modes, int defaultIndex) {
        super(name, description);
        this.modes = modes;
        this.index = defaultIndex;
    }

    public String getValue() { return modes[index]; }
    public int getIndex() { return index; }

    public void setIndex(int index) {
        this.index = Math.max(0, Math.min(modes.length - 1, index));
    }

    public void cycle() {
        index = (index + 1) % modes.length;
    }

    public String[] getModes() { return modes; }

    @Override
    public String getValueString() { return getValue(); }
}
