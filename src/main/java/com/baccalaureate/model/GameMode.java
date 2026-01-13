package com.baccalaureate.model;

public enum GameMode {
    SOLO("Solo Mode"),
    MULTIPLAYER("Multiplayer Mode");

    private final String displayName;

    GameMode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
