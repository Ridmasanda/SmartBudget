package com.smartbudget.dto;

import java.math.BigDecimal;

public record MonthlySummary(
        int year,
        int month,
        String label,
        String shortLabel,
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal netBalance,
        BigDecimal savingsRate
) {
}
