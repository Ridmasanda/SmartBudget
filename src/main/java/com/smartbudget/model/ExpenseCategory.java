package com.smartbudget.model;

/**
 * Supported expense categories for tracking and budgeting.
 */
public enum ExpenseCategory {
    FOOD("Food & Dining", "#ef4444", "bi-cup-hot"),
    TRANSPORT("Transport", "#f97316", "bi-bus-front"),
    HOUSING("Housing & Rent", "#6366f1", "bi-house-door"),
    UTILITIES("Utilities & Bills", "#0ea5e9", "bi-lightning-charge"),
    HEALTHCARE("Healthcare", "#ec4899", "bi-heart-pulse"),
    EDUCATION("Education", "#8b5cf6", "bi-mortarboard"),
    ENTERTAINMENT("Entertainment", "#14b8a6", "bi-controller"),
    SHOPPING("Shopping", "#f59e0b", "bi-bag"),
    SAVINGS("Savings", "#10b981", "bi-piggy-bank"),
    OTHER("Other", "#64748b", "bi-tag");

    private final String displayName;
    private final String color;
    private final String icon;

    ExpenseCategory(String displayName, String color, String icon) {
        this.displayName = displayName;
        this.color = color;
        this.icon = icon;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getColor() {
        return color;
    }

    public String getIcon() {
        return icon;
    }
}
