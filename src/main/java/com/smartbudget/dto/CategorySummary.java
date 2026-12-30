package com.smartbudget.dto;

import com.smartbudget.model.ExpenseCategory;

import java.math.BigDecimal;

public record CategorySummary(
        ExpenseCategory category,
        String label,
        String color,
        String icon,
        BigDecimal totalAmount,
        BigDecimal percentage,
        long transactionCount,
        BigDecimal budgetLimit,
        BigDecimal remainingBudget
) {
    public boolean hasBudget() {
        return budgetLimit != null;
    }

    public boolean isOverBudget() {
        return remainingBudget != null && remainingBudget.compareTo(BigDecimal.ZERO) < 0;
    }
}
