package com.ejemplo.atmospherebase.module;

public enum Category {
    MOVEMENT("Movement"),
    VISUAL("Visual");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
