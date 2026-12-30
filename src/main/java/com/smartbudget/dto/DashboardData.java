package com.smartbudget.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardData(
        int year,
        int month,
        String monthLabel,
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal availableBalance,
        BigDecimal selectedMonthIncome,
        BigDecimal selectedMonthExpense,
        BigDecimal monthlyBudgetLimit,
        BigDecimal monthlyBudgetRemaining,
        int monthlyBudgetPercent,
        boolean hasMonthlyBudget,
        boolean monthlyBudgetOver,
        List<RecentTransaction> recentTransactions,
        List<String> trendLabels,
        List<BigDecimal> trendIncomes,
        List<BigDecimal> trendExpenses,
        List<String> categoryLabels,
        List<BigDecimal> categoryAmounts,
        List<String> categoryColors
) {
}
