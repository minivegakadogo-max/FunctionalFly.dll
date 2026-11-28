package com.ejemplo.atmospherebase.module;

public enum Category {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    VISUAL("Visual"),
    UTILITY("Utility");

    private final String displayName;

    Category(String displayName) { this.displayName = displayName; }
    public String displayName() { return displayName; }
}
