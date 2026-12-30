package com.smartbudget.service;

import com.smartbudget.dto.BudgetProgress;
import com.smartbudget.dto.DashboardData;
import com.smartbudget.dto.RecentTransaction;
import com.smartbudget.model.Expense;
import com.smartbudget.model.ExpenseCategory;
import com.smartbudget.model.Income;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final IncomeService incomeService;
    private final ExpenseService expenseService;
    private final BudgetService budgetService;

    public DashboardService(IncomeService incomeService, ExpenseService expenseService, BudgetService budgetService) {
        this.incomeService = incomeService;
        this.expenseService = expenseService;
        this.budgetService = budgetService;
    }

    public DashboardData getDashboardData(int year, int month) {
        YearMonth selected = YearMonth.of(year, month);
        String monthLabel = selected.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + year;

        BigDecimal totalIncome = incomeService.getTotalIncome();
        BigDecimal totalExpense = expenseService.getTotalExpense();
        BigDecimal availableBalance = totalIncome.subtract(totalExpense);

        BigDecimal selectedMonthIncome = incomeService.getMonthlyIncome(year, month);
        BigDecimal selectedMonthExpense = expenseService.getMonthlyExpense(year, month);

        // Prefer overall monthly budget; if none exists, fall back to sum of category budgets for that month
        Optional<BudgetProgress> overallProgress = budgetService.getOverallBudgetProgress(year, month);
        BigDecimal monthlyBudgetLimit;
        BigDecimal monthlyBudgetRemaining;
        int monthlyBudgetPercent;
        boolean hasMonthlyBudget;
        boolean monthlyBudgetOver;

        if (overallProgress.isPresent()) {
            BudgetProgress bp = overallProgress.get();
            monthlyBudgetLimit = bp.getBudget().getLimitAmount();
            monthlyBudgetRemaining = bp.getRemaining();
            monthlyBudgetPercent = bp.getPercentUsed();
            hasMonthlyBudget = true;
            monthlyBudgetOver = bp.isOverBudget();
        } else {
            BigDecimal categoryBudgetSum = budgetService.getTotalCategoryBudgetSum(year, month);
            if (categoryBudgetSum.compareTo(BigDecimal.ZERO) > 0) {
                monthlyBudgetLimit = categoryBudgetSum;
                monthlyBudgetRemaining = categoryBudgetSum.subtract(selectedMonthExpense);
                monthlyBudgetPercent = selectedMonthExpense.multiply(BigDecimal.valueOf(100))
                        .divide(categoryBudgetSum, 0, java.math.RoundingMode.HALF_UP)
                        .intValue();
                hasMonthlyBudget = true;
                monthlyBudgetOver = selectedMonthExpense.compareTo(categoryBudgetSum) > 0;
            } else {
                monthlyBudgetLimit = BigDecimal.ZERO;
                monthlyBudgetRemaining = BigDecimal.ZERO;
                monthlyBudgetPercent = 0;
                hasMonthlyBudget = false;
                monthlyBudgetOver = false;
            }
        }

        // Combine latest incomes & expenses, sort newest first, keep top 8
        List<RecentTransaction> combined = new ArrayList<>();
        for (Income i : incomeService.findRecentTop5()) {
            combined.add(new RecentTransaction(
                    "INCOME",
                    i.getSource(),
                    "Income",
                    "#10b981",
                    i.getAmount(),
                    i.getIncomeDate(),
                    "/incomes/" + i.getId() + "/edit"
            ));
        }
        for (Expense e : expenseService.findRecentTop5()) {
            combined.add(new RecentTransaction(
                    "EXPENSE",
                    e.getTitle(),
                    e.getCategory().getDisplayName(),
                    e.getCategory().getColor(),
                    e.getAmount(),
                    e.getExpenseDate(),
                    "/expenses/" + e.getId() + "/edit"
            ));
        }
        combined.sort(Comparator.comparing(RecentTransaction::date).reversed());
        List<RecentTransaction> recentTransactions = combined.size() > 8 ? combined.subList(0, 8) : combined;

        // 6-month income vs expense trend ending at selected month
        List<String> trendLabels = new ArrayList<>();
        List<BigDecimal> trendIncomes = new ArrayList<>();
        List<BigDecimal> trendExpenses = new ArrayList<>();
        for (int offset = 5; offset >= 0; offset--) {
            YearMonth ym = selected.minusMonths(offset);
            trendLabels.add(ym.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + ym.getYear());
            trendIncomes.add(incomeService.getMonthlyIncome(ym.getYear(), ym.getMonthValue()));
            trendExpenses.add(expenseService.getMonthlyExpense(ym.getYear(), ym.getMonthValue()));
        }

        // Category breakdown for selected month
        List<String> categoryLabels = new ArrayList<>();
        List<BigDecimal> categoryAmounts = new ArrayList<>();
        List<String> categoryColors = new ArrayList<>();
        for (Object[] row : expenseService.getCategoryTotalsForMonth(year, month)) {
            ExpenseCategory category = (ExpenseCategory) row[0];
            BigDecimal sum = (BigDecimal) row[1];
            categoryLabels.add(category.getDisplayName());
            categoryAmounts.add(sum);
            categoryColors.add(category.getColor());
        }

        return new DashboardData(
                year,
                month,
                monthLabel,
                totalIncome,
                totalExpense,
                availableBalance,
                selectedMonthIncome,
                selectedMonthExpense,
                monthlyBudgetLimit,
                monthlyBudgetRemaining,
                monthlyBudgetPercent,
                hasMonthlyBudget,
                monthlyBudgetOver,
                recentTransactions,
                trendLabels,
                trendIncomes,
                trendExpenses,
                categoryLabels,
                categoryAmounts,
                categoryColors
        );
    }
}
