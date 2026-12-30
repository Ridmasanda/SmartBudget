package com.smartbudget.controller;

import com.smartbudget.dto.BudgetProgress;
import com.smartbudget.model.Budget;
import com.smartbudget.model.ExpenseCategory;
import com.smartbudget.service.BudgetService;
import com.smartbudget.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/budgets")
public class BudgetController {

    private final BudgetService budgetService;
    private final ExpenseService expenseService;

    public BudgetController(BudgetService budgetService, ExpenseService expenseService) {
        this.budgetService = budgetService;
        this.expenseService = expenseService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            Model model
    ) {
        LocalDate now = LocalDate.now();
        int selectedYear = (year == null || year < 2000 || year > 2100) ? now.getYear() : year;
        int selectedMonth = (month == null || month < 1 || month > 12) ? now.getMonthValue() : month;

        List<BudgetProgress> allProgress = budgetService.getBudgetProgressForMonth(selectedYear, selectedMonth);
        BudgetProgress overallBudget = allProgress.stream()
                .filter(bp -> bp.getBudget().isOverall())
                .findFirst()
                .orElse(null);
        List<BudgetProgress> categoryBudgets = allProgress.stream()
                .filter(bp -> !bp.getBudget().isOverall())
                .toList();

        BigDecimal totalMonthSpent = expenseService.getMonthlyExpense(selectedYear, selectedMonth);
        BigDecimal totalCategoryBudget = budgetService.getTotalCategoryBudgetSum(selectedYear, selectedMonth);
        String monthLabel = YearMonth.of(selectedYear, selectedMonth)
                .getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + selectedYear;

        model.addAttribute("overallBudget", overallBudget);
        model.addAttribute("categoryBudgets", categoryBudgets);
        model.addAttribute("totalMonthSpent", totalMonthSpent);
        model.addAttribute("totalCategoryBudget", totalCategoryBudget);
        model.addAttribute("monthLabel", monthLabel);
        model.addAttribute("selectedYear", selectedYear);
        model.addAttribute("selectedMonth", selectedMonth);
        model.addAttribute("months", Month.values());
        model.addAttribute("years", IntStream.rangeClosed(now.getYear() - 3, now.getYear() + 2).boxed().toList());
        model.addAttribute("activePage", "budgets");
        return "budgets/list";
    }

    @GetMapping("/new")
    public String showCreateForm(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            Model model
    ) {
        LocalDate now = LocalDate.now();
        Budget budget = new Budget();
        budget.setBudgetYear((year == null || year < 2000 || year > 2100) ? now.getYear() : year);
        budget.setBudgetMonth((month == null || month < 1 || month > 12) ? now.getMonthValue() : month);
        populateFormModel(model, budget, false);
        return "budgets/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("budget") Budget budget,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateFormModel(model, budget, false);
            return "budgets/form";
        }
        try {
            budgetService.create(budget);
            redirectAttributes.addFlashAttribute("successMessage", "Budget saved successfully.");
            return "redirect:/budgets?year=" + budget.getBudgetYear() + "&month=" + budget.getBudgetMonth();
        } catch (IllegalStateException ex) {
            model.addAttribute("formError", ex.getMessage());
            populateFormModel(model, budget, false);
            return "budgets/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Budget budget = budgetService.findById(id);
        populateFormModel(model, budget, true);
        return "budgets/form";
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("budget") Budget budget,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            budget.setId(id);
            populateFormModel(model, budget, true);
            return "budgets/form";
        }
        try {
            budgetService.update(id, budget);
            redirectAttributes.addFlashAttribute("successMessage", "Budget updated successfully.");
            return "redirect:/budgets?year=" + budget.getBudgetYear() + "&month=" + budget.getBudgetMonth();
        } catch (IllegalStateException ex) {
            budget.setId(id);
            model.addAttribute("formError", ex.getMessage());
            populateFormModel(model, budget, true);
            return "budgets/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(
            @PathVariable Long id,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            RedirectAttributes redirectAttributes
    ) {
        budgetService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Budget deleted successfully.");
        if (year != null && month != null) {
            return "redirect:/budgets?year=" + year + "&month=" + month;
        }
        return "redirect:/budgets";
    }

    private void populateFormModel(Model model, Budget budget, boolean isEdit) {
        LocalDate now = LocalDate.now();
        model.addAttribute("budget", budget);
        model.addAttribute("categories", ExpenseCategory.values());
        model.addAttribute("months", Month.values());
        model.addAttribute("years", IntStream.rangeClosed(now.getYear() - 3, now.getYear() + 2).boxed().toList());
        model.addAttribute("isEdit", isEdit);
        model.addAttribute("activePage", "budgets");
    }
}
