package com.smartbudget.controller;

import com.smartbudget.model.Expense;
import com.smartbudget.model.ExpenseCategory;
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
import java.util.List;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) ExpenseCategory category,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            Model model
    ) {
        LocalDate now = LocalDate.now();
        boolean validPeriod = (year != null && month != null && year >= 2000 && year <= 2100 && month >= 1 && month <= 12);

        List<Expense> expenses = expenseService.findFiltered(
                category,
                validPeriod ? year : null,
                validPeriod ? month : null
        );
        BigDecimal totalAmount = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("expenses", expenses);
        model.addAttribute("totalAmount", totalAmount);
        model.addAttribute("categories", ExpenseCategory.values());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("selectedYear", validPeriod ? year : null);
        model.addAttribute("selectedMonth", validPeriod ? month : null);
        model.addAttribute("isFiltered", category != null || validPeriod);
        model.addAttribute("months", Month.values());
        model.addAttribute("years", IntStream.rangeClosed(now.getYear() - 3, now.getYear() + 2).boxed().toList());
        model.addAttribute("activePage", "expenses");
        return "expenses/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        Expense expense = new Expense();
        expense.setExpenseDate(LocalDate.now());
        model.addAttribute("expense", expense);
        model.addAttribute("categories", ExpenseCategory.values());
        model.addAttribute("isEdit", false);
        model.addAttribute("activePage", "expenses");
        return "expenses/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("expense") Expense expense,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", ExpenseCategory.values());
            model.addAttribute("isEdit", false);
            model.addAttribute("activePage", "expenses");
            return "expenses/form";
        }
        expenseService.create(expense);
        redirectAttributes.addFlashAttribute("successMessage", "Expense added successfully.");
        return "redirect:/expenses";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Expense expense = expenseService.findById(id);
        model.addAttribute("expense", expense);
        model.addAttribute("categories", ExpenseCategory.values());
        model.addAttribute("isEdit", true);
        model.addAttribute("activePage", "expenses");
        return "expenses/form";
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("expense") Expense expense,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            expense.setId(id);
            model.addAttribute("categories", ExpenseCategory.values());
            model.addAttribute("isEdit", true);
            model.addAttribute("activePage", "expenses");
            return "expenses/form";
        }
        expenseService.update(id, expense);
        redirectAttributes.addFlashAttribute("successMessage", "Expense updated successfully.");
        return "redirect:/expenses";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        expenseService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Expense deleted successfully.");
        return "redirect:/expenses";
    }
}
