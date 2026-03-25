package com.progresstracker.model;

public enum TaskPriority {
    LOW("#808080"),
    MEDIUM("#2196F3"),
    HIGH("#FF9800"),
    CRITICAL("#F44336");

    private final String color;

    TaskPriority(String color) {
        this.color = color;
    }

    public String getColor() {
        return color;
    }
}
