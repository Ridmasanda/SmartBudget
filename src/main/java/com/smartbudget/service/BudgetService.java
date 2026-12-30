package com.smartbudget.service;

import com.smartbudget.dto.BudgetProgress;
import com.smartbudget.exception.ResourceNotFoundException;
import com.smartbudget.model.Budget;
import com.smartbudget.model.ExpenseCategory;
import com.smartbudget.repository.BudgetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final ExpenseService expenseService;

    public BudgetService(BudgetRepository budgetRepository, ExpenseService expenseService) {
        this.budgetRepository = budgetRepository;
        this.expenseService = expenseService;
    }

    public Budget findById(Long id) {
        return budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found (ID: " + id + ")."));
    }

    public Optional<Budget> findOverallBudget(int year, int month) {
        return budgetRepository.findByBudgetYearAndBudgetMonthAndCategoryKey(year, month, Budget.OVERALL_KEY);
    }

    public Map<ExpenseCategory, BigDecimal> getCategoryBudgetMap(int year, int month) {
        List<Budget> budgets = budgetRepository.findByBudgetYearAndBudgetMonthOrderByCategoryKeyAsc(year, month);
        Map<ExpenseCategory, BigDecimal> map = new HashMap<>();
        for (Budget b : budgets) {
            if (b.getCategory() != null) {
                map.put(b.getCategory(), b.getLimitAmount());
            }
        }
        return map;
    }

    public List<BudgetProgress> getBudgetProgressForMonth(int year, int month) {
        List<Budget> budgets = budgetRepository.findByBudgetYearAndBudgetMonthOrderByCategoryKeyAsc(year, month);
        return budgets.stream()
                .sorted(Comparator.comparing((Budget b) -> !b.isOverall())
                        .thenComparing(Budget::getCategoryLabel))
                .map(b -> {
                    BigDecimal spent = b.isOverall()
                            ? expenseService.getMonthlyExpense(year, month)
                            : expenseService.getCategoryExpenseForMonth(b.getCategory(), year, month);
                    return new BudgetProgress(b, spent);
                })
                .toList();
    }

    public Optional<BudgetProgress> getOverallBudgetProgress(int year, int month) {
        return findOverallBudget(year, month).map(b -> {
            BigDecimal spent = expenseService.getMonthlyExpense(year, month);
            return new BudgetProgress(b, spent);
        });
    }

    public BigDecimal getTotalCategoryBudgetSum(int year, int month) {
        return budgetRepository.findByBudgetYearAndBudgetMonthOrderByCategoryKeyAsc(year, month).stream()
                .filter(b -> !b.isOverall())
                .map(Budget::getLimitAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public Budget create(Budget budget) {
        budget.setId(null);
        budget.syncCategoryKey();
        Optional<Budget> duplicate = budgetRepository.findByBudgetYearAndBudgetMonthAndCategoryKey(
                budget.getBudgetYear(),
                budget.getBudgetMonth(),
                budget.getCategoryKey()
        );
        if (duplicate.isPresent()) {
            throw new IllegalStateException(
                    "A budget for " + budget.getCategoryLabel() + " in " + budget.getMonthLabel()
                            + " already exists. Edit the existing budget instead."
            );
        }
        return budgetRepository.save(budget);
    }

    @Transactional
    public Budget update(Long id, Budget updated) {
        Budget existing = findById(id);
        updated.syncCategoryKey();

        Optional<Budget> duplicate = budgetRepository.findByBudgetYearAndBudgetMonthAndCategoryKey(
                updated.getBudgetYear(),
                updated.getBudgetMonth(),
                updated.getCategoryKey()
        );
        if (duplicate.isPresent() && !duplicate.get().getId().equals(id)) {
            throw new IllegalStateException(
                    "Another budget for " + updated.getCategoryLabel() + " in " + updated.getMonthLabel()
                            + " already exists."
            );
        }

        existing.setBudgetYear(updated.getBudgetYear());
        existing.setBudgetMonth(updated.getBudgetMonth());
        existing.setCategory(updated.getCategory());
        existing.setLimitAmount(updated.getLimitAmount());
        existing.syncCategoryKey();
        return budgetRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Budget existing = findById(id);
        budgetRepository.delete(existing);
    }
}
