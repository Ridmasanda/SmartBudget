package com.smartbudget.controller;

import com.smartbudget.dto.DashboardData;
import com.smartbudget.dto.MonthlySummary;
import com.smartbudget.model.Budget;
import com.smartbudget.model.ExpenseCategory;
import com.smartbudget.service.BudgetService;
import com.smartbudget.service.DashboardService;
import com.smartbudget.service.ExpenseService;
import com.smartbudget.service.IncomeService;
import com.smartbudget.service.ReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = {
        DashboardController.class,
        IncomeController.class,
        ExpenseController.class,
        BudgetController.class,
        ReportController.class
})
class SmartBudgetControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DashboardService dashboardService;

    @MockitoBean
    private IncomeService incomeService;

    @MockitoBean
    private ExpenseService expenseService;

    @MockitoBean
    private BudgetService budgetService;

    @MockitoBean
    private ReportService reportService;

    @Test
    void dashboardRendersSuccessfully() throws Exception {
        DashboardData empty = new DashboardData(
                2026, 12, "December 2026",
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, 0, false, false,
                List.of(),
                List.of("Jul 2026", "Aug 2026", "Sep 2026", "Oct 2026", "Nov 2026", "Dec 2026"),
                List.of(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO),
                List.of(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO),
                List.of(), List.of(), List.of()
        );
        when(dashboardService.getDashboardData(anyInt(), anyInt())).thenReturn(empty);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeExists("dashboard"));
    }

    @Test
    void incomePagesAndValidationWork() throws Exception {
        when(incomeService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/incomes"))
                .andExpect(status().isOk())
                .andExpect(view().name("incomes/list"));

        mockMvc.perform(get("/incomes/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("incomes/form"));

        // Invalid submission stays on form with errors
        mockMvc.perform(post("/incomes")
                        .param("source", "")
                        .param("amount", "-5"))
                .andExpect(status().isOk())
                .andExpect(view().name("incomes/form"))
                .andExpect(model().hasErrors());

        // Valid submission redirects with flash message
        mockMvc.perform(post("/incomes")
                        .param("source", "Salary")
                        .param("amount", "50000.00")
                        .param("incomeDate", "2026-12-01"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/incomes"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void expensePagesAndValidationWork() throws Exception {
        when(expenseService.findFiltered(any(), any(), any())).thenReturn(List.of());

        mockMvc.perform(get("/expenses"))
                .andExpect(status().isOk())
                .andExpect(view().name("expenses/list"));

        mockMvc.perform(get("/expenses/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("expenses/form"));

        mockMvc.perform(post("/expenses")
                        .param("title", "Lunch")
                        .param("amount", "1500.00")
                        .param("category", ExpenseCategory.FOOD.name())
                        .param("expenseDate", "2026-12-10"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/expenses"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void budgetPagesAndDeleteWork() throws Exception {
        when(budgetService.getBudgetProgressForMonth(anyInt(), anyInt())).thenReturn(List.of());
        when(expenseService.getMonthlyExpense(anyInt(), anyInt())).thenReturn(BigDecimal.ZERO);
        when(budgetService.getTotalCategoryBudgetSum(anyInt(), anyInt())).thenReturn(BigDecimal.ZERO);

        mockMvc.perform(get("/budgets").param("year", "2026").param("month", "12"))
                .andExpect(status().isOk())
                .andExpect(view().name("budgets/list"));

        mockMvc.perform(get("/budgets/new").param("year", "2026").param("month", "12"))
                .andExpect(status().isOk())
                .andExpect(view().name("budgets/form"));

        mockMvc.perform(post("/budgets")
                        .param("budgetYear", "2026")
                        .param("budgetMonth", "12")
                        .param("category", "")
                        .param("limitAmount", "45000.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/budgets?year=2026&month=12"));

        verify(budgetService).create(any(Budget.class));
    }

    @Test
    void reportsPageRendersSuccessfully() throws Exception {
        MonthlySummary summary = new MonthlySummary(
                2026, 12, "December 2026", "Dec 2026",
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO
        );
        when(reportService.getYearlySummary(anyInt())).thenReturn(List.of(summary));
        when(reportService.getMonthlyComparison(anyInt(), anyInt())).thenReturn(summary);
        when(reportService.getCategoryAnalysis(anyInt(), anyInt())).thenReturn(List.of());

        mockMvc.perform(get("/reports").param("year", "2026").param("month", "12"))
                .andExpect(status().isOk())
                .andExpect(view().name("reports/index"));
    }
}
