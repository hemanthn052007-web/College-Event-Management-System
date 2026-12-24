package com.college.events.model;

/**
 * Event categories shown in forms, filters, and badges.
 */
public enum Category {
    TECHNICAL("Technical"),
    CULTURAL("Cultural"),
    SPORTS("Sports");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
