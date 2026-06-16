package com.pexifey.pexlineclient.module;

public enum Category {
    HUD("HUD"),
    RENDER("Render"),
    GAMEPLAY("Gameplay"),
    PERFORMANCE("Performance"),
    MISC("Misc");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }
}
