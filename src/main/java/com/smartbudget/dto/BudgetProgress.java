package com.smartbudget.dto;

import com.smartbudget.model.Budget;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class BudgetProgress {

    private final Budget budget;
    private final BigDecimal spent;
    private final BigDecimal remaining;
    private final int percentUsed;
    private final int barWidth;
    private final boolean overBudget;
    private final String statusLabel;
    private final String badgeClass;
    private final String progressBarClass;

    public BudgetProgress(Budget budget, BigDecimal spent) {
        this.budget = budget;
        this.spent = spent == null ? BigDecimal.ZERO : spent;
        BigDecimal limit = budget.getLimitAmount();
        this.remaining = limit.subtract(this.spent);
        this.overBudget = this.spent.compareTo(limit) > 0;

        if (limit.compareTo(BigDecimal.ZERO) > 0) {
            this.percentUsed = this.spent.multiply(BigDecimal.valueOf(100))
                    .divide(limit, 0, RoundingMode.HALF_UP)
                    .intValue();
        } else {
            this.percentUsed = 0;
        }
        this.barWidth = Math.min(this.percentUsed, 100);

        if (this.overBudget) {
            this.statusLabel = "Over Budget";
            this.badgeClass = "bg-danger-subtle text-danger";
            this.progressBarClass = "bg-danger";
        } else if (this.percentUsed >= 80) {
            this.statusLabel = "Near Limit";
            this.badgeClass = "bg-warning-subtle text-warning-emphasis";
            this.progressBarClass = "bg-warning";
        } else {
            this.statusLabel = "On Track";
            this.badgeClass = "bg-success-subtle text-success";
            this.progressBarClass = "bg-success";
        }
    }

    public Budget getBudget() {
        return budget;
    }

    public BigDecimal getSpent() {
        return spent;
    }

    public BigDecimal getRemaining() {
        return remaining;
    }

    public int getPercentUsed() {
        return percentUsed;
    }

    public int getBarWidth() {
        return barWidth;
    }

    public boolean isOverBudget() {
        return overBudget;
    }

    public String getStatusLabel() {
        return statusLabel;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public String getProgressBarClass() {
        return progressBarClass;
    }
}
