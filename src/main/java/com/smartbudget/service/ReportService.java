package com.smartbudget.service;

import com.smartbudget.dto.CategorySummary;
import com.smartbudget.dto.MonthlySummary;
import com.smartbudget.model.ExpenseCategory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final IncomeService incomeService;
    private final ExpenseService expenseService;
    private final BudgetService budgetService;

    public ReportService(IncomeService incomeService, ExpenseService expenseService, BudgetService budgetService) {
        this.incomeService = incomeService;
        this.expenseService = expenseService;
        this.budgetService = budgetService;
    }

    public List<MonthlySummary> getYearlySummary(int year) {
        List<MonthlySummary> summaries = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            BigDecimal income = incomeService.getMonthlyIncome(year, month);
            BigDecimal expense = expenseService.getMonthlyExpense(year, month);
            BigDecimal net = income.subtract(expense);
            BigDecimal savingsRate = BigDecimal.ZERO;
            if (income.compareTo(BigDecimal.ZERO) > 0) {
                savingsRate = net.multiply(BigDecimal.valueOf(100))
                        .divide(income, 1, RoundingMode.HALF_UP);
            }
            Month m = Month.of(month);
            summaries.add(new MonthlySummary(
                    year,
                    month,
                    m.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                    m.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                    income,
                    expense,
                    net,
                    savingsRate
            ));
        }
        return summaries;
    }

    public MonthlySummary getMonthlyComparison(int year, int month) {
        BigDecimal income = incomeService.getMonthlyIncome(year, month);
        BigDecimal expense = expenseService.getMonthlyExpense(year, month);
        BigDecimal net = income.subtract(expense);
        BigDecimal savingsRate = BigDecimal.ZERO;
        if (income.compareTo(BigDecimal.ZERO) > 0) {
            savingsRate = net.multiply(BigDecimal.valueOf(100))
                    .divide(income, 1, RoundingMode.HALF_UP);
        }
        YearMonth ym = YearMonth.of(year, month);
        return new MonthlySummary(
                year,
                month,
                ym.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + year,
                ym.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + year,
                income,
                expense,
                net,
                savingsRate
        );
    }

    public List<CategorySummary> getCategoryAnalysis(int year, int month) {
        List<Object[]> rows = expenseService.getCategoryTotalsForMonth(year, month);
        BigDecimal monthTotal = expenseService.getMonthlyExpense(year, month);
        Map<ExpenseCategory, BigDecimal> categoryBudgets = budgetService.getCategoryBudgetMap(year, month);

        List<CategorySummary> summaries = new ArrayList<>();
        for (Object[] row : rows) {
            ExpenseCategory category = (ExpenseCategory) row[0];
            BigDecimal amount = (BigDecimal) row[1];
            long count = ((Number) row[2]).longValue();

            BigDecimal pct = BigDecimal.ZERO;
            if (monthTotal.compareTo(BigDecimal.ZERO) > 0) {
                pct = amount.multiply(BigDecimal.valueOf(100))
                        .divide(monthTotal, 1, RoundingMode.HALF_UP);
            }

            BigDecimal budgetLimit = categoryBudgets.get(category);
            BigDecimal remaining = budgetLimit == null ? null : budgetLimit.subtract(amount);

            summaries.add(new CategorySummary(
                    category,
                    category.getDisplayName(),
                    category.getColor(),
                    category.getIcon(),
                    amount,
                    pct,
                    count,
                    budgetLimit,
                    remaining
            ));
        }
        return summaries;
    }
}
