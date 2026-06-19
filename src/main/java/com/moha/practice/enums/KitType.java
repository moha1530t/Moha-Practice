package com.moha.practice.enums;

public enum KitType {
    SUMO("Sumo"),
    BEDFIGHT("BedFight"),
    FIREBALL_FIGHT("Fireball Fight");

    private final String displayName;

    KitType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
