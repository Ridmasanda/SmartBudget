package com.smartbudget.service;

import com.smartbudget.exception.ResourceNotFoundException;
import com.smartbudget.model.Expense;
import com.smartbudget.model.ExpenseCategory;
import com.smartbudget.repository.ExpenseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public List<Expense> findAll() {
        return expenseRepository.findAllByOrderByExpenseDateDescIdDesc();
    }

    public List<Expense> findFiltered(ExpenseCategory category, Integer year, Integer month) {
        boolean hasPeriod = (year != null && month != null);
        if (category != null && hasPeriod) {
            YearMonth ym = YearMonth.of(year, month);
            return expenseRepository.findByCategoryAndExpenseDateBetweenOrderByExpenseDateDescIdDesc(
                    category, ym.atDay(1), ym.atEndOfMonth());
        } else if (category != null) {
            return expenseRepository.findByCategoryOrderByExpenseDateDescIdDesc(category);
        } else if (hasPeriod) {
            YearMonth ym = YearMonth.of(year, month);
            return expenseRepository.findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(
                    ym.atDay(1), ym.atEndOfMonth());
        }
        return findAll();
    }

    public Expense findById(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense record not found (ID: " + id + ")."));
    }

    public BigDecimal getTotalExpense() {
        BigDecimal total = expenseRepository.sumAllAmounts();
        return total == null ? BigDecimal.ZERO : total;
    }

    public BigDecimal getMonthlyExpense(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        return getExpenseBetween(ym.atDay(1), ym.atEndOfMonth());
    }

    public BigDecimal getExpenseBetween(LocalDate start, LocalDate end) {
        BigDecimal total = expenseRepository.sumAmountsBetween(start, end);
        return total == null ? BigDecimal.ZERO : total;
    }

    public BigDecimal getCategoryExpenseForMonth(ExpenseCategory category, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        BigDecimal total = expenseRepository.sumAmountsByCategoryBetween(category, ym.atDay(1), ym.atEndOfMonth());
        return total == null ? BigDecimal.ZERO : total;
    }

    public List<Object[]> getCategoryTotalsForMonth(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        return expenseRepository.findCategoryTotalsBetween(ym.atDay(1), ym.atEndOfMonth());
    }

    public List<Expense> findRecentTop5() {
        return expenseRepository.findTop5ByOrderByExpenseDateDescIdDesc();
    }

    @Transactional
    public Expense create(Expense expense) {
        expense.setId(null);
        expense.setTitle(expense.getTitle().trim());
        if (expense.getNotes() != null) {
            expense.setNotes(expense.getNotes().trim());
        }
        return expenseRepository.save(expense);
    }

    @Transactional
    public Expense update(Long id, Expense updated) {
        Expense existing = findById(id);
        existing.setTitle(updated.getTitle().trim());
        existing.setAmount(updated.getAmount());
        existing.setCategory(updated.getCategory());
        existing.setExpenseDate(updated.getExpenseDate());
        existing.setNotes(updated.getNotes() == null ? null : updated.getNotes().trim());
        return expenseRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Expense existing = findById(id);
        expenseRepository.delete(existing);
    }
}
