package com.smartbudget.repository;

import com.smartbudget.model.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findByBudgetYearAndBudgetMonthOrderByCategoryKeyAsc(Integer budgetYear, Integer budgetMonth);

    Optional<Budget> findByBudgetYearAndBudgetMonthAndCategoryKey(
            Integer budgetYear,
            Integer budgetMonth,
            String categoryKey
    );

    List<Budget> findAllByOrderByBudgetYearDescBudgetMonthDescCategoryKeyAsc();
}
