package com.smartbudget.service;

import com.smartbudget.dto.BudgetProgress;
import com.smartbudget.dto.CategorySummary;
import com.smartbudget.dto.DashboardData;
import com.smartbudget.exception.ResourceNotFoundException;
import com.smartbudget.model.Budget;
import com.smartbudget.model.Expense;
import com.smartbudget.model.ExpenseCategory;
import com.smartbudget.model.Income;
import com.smartbudget.repository.BudgetRepository;
import com.smartbudget.repository.ExpenseRepository;
import com.smartbudget.repository.IncomeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SmartBudgetServiceTests {

    @Mock
    private IncomeRepository incomeRepository;

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private BudgetRepository budgetRepository;

    @InjectMocks
    private IncomeService incomeService;

    @InjectMocks
    private ExpenseService expenseService;

    @Test
    void incomeCreateTrimsFieldsAndSaves() {
        Income income = new Income("  Salary  ", new BigDecimal("120000.00"), LocalDate.of(2026, 12, 1), "  Dec pay  ");
        when(incomeRepository.save(any(Income.class))).thenAnswer(inv -> inv.getArgument(0));

        Income saved = incomeService.create(income);
        assertEquals("Salary", saved.getSource());
        assertEquals("Dec pay", saved.getNotes());
        assertEquals(new BigDecimal("120000.00"), saved.getAmount());
    }

    @Test
    void incomeFindByIdThrowsWhenMissing() {
        when(incomeRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> incomeService.findById(99L));
    }

    @Test
    void expenseUpdatePersistsUpdatedCategoryAndAmount() {
        Expense existing = new Expense("Coffee", new BigDecimal("500.00"), ExpenseCategory.FOOD, LocalDate.of(2026, 12, 5), null);
        existing.setId(10L);
        Expense updated = new Expense("  Lunch  ", new BigDecimal("1250.50"), ExpenseCategory.FOOD, LocalDate.of(2026, 12, 6), "  Team lunch ");

        when(expenseRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(expenseRepository.save(any(Expense.class))).thenAnswer(inv -> inv.getArgument(0));

        Expense result = expenseService.update(10L, updated);
        assertEquals("Lunch", result.getTitle());
        assertEquals(new BigDecimal("1250.50"), result.getAmount());
        assertEquals("Team lunch", result.getNotes());
        verify(expenseRepository).save(existing);
    }

    @Test
    void budgetCreateRejectsDuplicatePeriodAndCategory() {
        BudgetService budgetService = new BudgetService(budgetRepository, expenseService);
        Budget existing = new Budget(2026, 12, ExpenseCategory.FOOD, new BigDecimal("15000.00"));
        existing.setId(1L);

        when(budgetRepository.findByBudgetYearAndBudgetMonthAndCategoryKey(2026, 12, "FOOD"))
                .thenReturn(Optional.of(existing));

        Budget duplicate = new Budget(2026, 12, ExpenseCategory.FOOD, new BigDecimal("20000.00"));
        assertThrows(IllegalStateException.class, () -> budgetService.create(duplicate));
    }

    @Test
    void budgetProgressComputesRemainingAndOverBudgetFlag() {
        Budget over = new Budget(2026, 12, ExpenseCategory.SHOPPING, new BigDecimal("10000.00"));
        BudgetProgress progress = new BudgetProgress(over, new BigDecimal("12500.00"));

        assertTrue(progress.isOverBudget());
        assertEquals(new BigDecimal("-2500.00"), progress.getRemaining());
        assertEquals(125, progress.getPercentUsed());
        assertEquals(100, progress.getBarWidth());
        assertEquals("Over Budget", progress.getStatusLabel());

        Budget ok = new Budget(2026, 12, ExpenseCategory.UTILITIES, new BigDecimal("10000.00"));
        BudgetProgress okProgress = new BudgetProgress(ok, new BigDecimal("4000.00"));
        assertFalse(okProgress.isOverBudget());
        assertEquals(new BigDecimal("6000.00"), okProgress.getRemaining());
        assertEquals(40, okProgress.getPercentUsed());
        assertEquals("On Track", okProgress.getStatusLabel());
    }

    @Test
    void dashboardDataComputesRealBalancesAndCharts() {
        BudgetService budgetService = new BudgetService(budgetRepository, expenseService);
        DashboardService dashboardService = new DashboardService(incomeService, expenseService, budgetService);

        when(incomeRepository.sumAllAmounts()).thenReturn(new BigDecimal("100000.00"));
        when(expenseRepository.sumAllAmounts()).thenReturn(new BigDecimal("35000.00"));
        when(incomeRepository.sumAmountsBetween(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(new BigDecimal("50000.00"));
        when(expenseRepository.sumAmountsBetween(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(new BigDecimal("20000.00"));

        Budget monthly = new Budget(2026, 12, null, new BigDecimal("40000.00"));
        when(budgetRepository.findByBudgetYearAndBudgetMonthAndCategoryKey(2026, 12, Budget.OVERALL_KEY))
                .thenReturn(Optional.of(monthly));
        when(incomeRepository.findTop5ByOrderByIncomeDateDescIdDesc()).thenReturn(List.of());
        when(expenseRepository.findTop5ByOrderByExpenseDateDescIdDesc()).thenReturn(List.of());
        when(expenseRepository.findCategoryTotalsBetween(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.<Object[]>of(new Object[]{ExpenseCategory.FOOD, new BigDecimal("12000.00"), 3L}));

        DashboardData data = dashboardService.getDashboardData(2026, 12);
        assertEquals(new BigDecimal("65000.00"), data.availableBalance());
        assertTrue(data.hasMonthlyBudget());
        assertEquals(new BigDecimal("20000.00"), data.monthlyBudgetRemaining());
        assertEquals(50, data.monthlyBudgetPercent());
        assertEquals(6, data.trendLabels().size());
        assertEquals(List.of("Food & Dining"), data.categoryLabels());
    }

    @Test
    void reportServiceComputesCategoryPercentageAndBudgetRemaining() {
        BudgetService budgetService = new BudgetService(budgetRepository, expenseService);
        ReportService reportService = new ReportService(incomeService, expenseService, budgetService);

        when(expenseRepository.findCategoryTotalsBetween(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(
                        new Object[]{ExpenseCategory.FOOD, new BigDecimal("15000.00"), 4L},
                        new Object[]{ExpenseCategory.TRANSPORT, new BigDecimal("5000.00"), 2L}
                ));
        when(expenseRepository.sumAmountsBetween(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(new BigDecimal("20000.00"));
        when(budgetRepository.findByBudgetYearAndBudgetMonthOrderByCategoryKeyAsc(eq(2026), eq(12)))
                .thenReturn(List.of(new Budget(2026, 12, ExpenseCategory.FOOD, new BigDecimal("18000.00"))));

        List<CategorySummary> analysis = reportService.getCategoryAnalysis(2026, 12);
        assertEquals(2, analysis.size());
        assertEquals(new BigDecimal("75.0"), analysis.get(0).percentage());
        assertEquals(new BigDecimal("3000.00"), analysis.get(0).remainingBudget());
        assertEquals(new BigDecimal("25.0"), analysis.get(1).percentage());
        assertFalse(analysis.get(1).hasBudget());
    }
}
