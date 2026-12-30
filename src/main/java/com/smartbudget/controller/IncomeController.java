package com.smartbudget.controller;

import com.smartbudget.model.Income;
import com.smartbudget.service.IncomeService;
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
@RequestMapping("/incomes")
public class IncomeController {

    private final IncomeService incomeService;

    public IncomeController(IncomeService incomeService) {
        this.incomeService = incomeService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            Model model
    ) {
        LocalDate now = LocalDate.now();
        boolean filtered = (year != null && month != null && year >= 2000 && year <= 2100 && month >= 1 && month <= 12);

        List<Income> incomes = filtered ? incomeService.findByMonth(year, month) : incomeService.findAll();
        BigDecimal totalAmount = incomes.stream()
                .map(Income::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("incomes", incomes);
        model.addAttribute("totalAmount", totalAmount);
        model.addAttribute("selectedYear", filtered ? year : now.getYear());
        model.addAttribute("selectedMonth", filtered ? month : now.getMonthValue());
        model.addAttribute("isFiltered", filtered);
        model.addAttribute("months", Month.values());
        model.addAttribute("years", IntStream.rangeClosed(now.getYear() - 3, now.getYear() + 2).boxed().toList());
        model.addAttribute("activePage", "incomes");
        return "incomes/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        Income income = new Income();
        income.setIncomeDate(LocalDate.now());
        model.addAttribute("income", income);
        model.addAttribute("isEdit", false);
        model.addAttribute("activePage", "incomes");
        return "incomes/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("income") Income income,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute("activePage", "incomes");
            return "incomes/form";
        }
        incomeService.create(income);
        redirectAttributes.addFlashAttribute("successMessage", "Income added successfully.");
        return "redirect:/incomes";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Income income = incomeService.findById(id);
        model.addAttribute("income", income);
        model.addAttribute("isEdit", true);
        model.addAttribute("activePage", "incomes");
        return "incomes/form";
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("income") Income income,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            income.setId(id);
            model.addAttribute("isEdit", true);
            model.addAttribute("activePage", "incomes");
            return "incomes/form";
        }
        incomeService.update(id, income);
        redirectAttributes.addFlashAttribute("successMessage", "Income updated successfully.");
        return "redirect:/incomes";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        incomeService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Income deleted successfully.");
        return "redirect:/incomes";
    }
}
