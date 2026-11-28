package com.ejemplo.atmospherebase.module;

public enum Category {
    COMBAT("⚔", "Combat"),
    MOVEMENT("✥", "Movement"),
    PLAYER("♟", "Player"),
    VISUAL("◉", "Visual"),
    MISC("⚙", "Misc");

    private final String icon;
    private final String displayName;

    Category(String icon, String displayName) {
        this.icon = icon;
        this.displayName = displayName;
    }

    public String icon() {
        return icon;
    }

    public String displayName() {
        return displayName;
    }
}
