package com.pexifey.pexlineclient.settings;

public class SliderSetting extends Setting {
    private double value;
    private final double min;
    private final double max;
    private final double increment;

    public SliderSetting(String name, String description, double defaultValue, double min, double max, double increment) {
        super(name, description);
        this.value = defaultValue;
        this.min = min;
        this.max = max;
        this.increment = increment;
    }

    public double getValue() { return value; }
    public float getValueF() { return (float) value; }
    public int getValueI() { return (int) value; }

    public void setValue(double value) {
        this.value = Math.max(min, Math.min(max, value));
    }

    public double getMin() { return min; }
    public double getMax() { return max; }
    public double getIncrement() { return increment; }

    @Override
    public String getValueString() {
        if (increment >= 1) return String.valueOf((int) value);
        return String.format("%.1f", value);
    }
}
