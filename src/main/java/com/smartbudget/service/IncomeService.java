package com.smartbudget.service;

import com.smartbudget.exception.ResourceNotFoundException;
import com.smartbudget.model.Income;
import com.smartbudget.repository.IncomeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class IncomeService {

    private final IncomeRepository incomeRepository;

    public IncomeService(IncomeRepository incomeRepository) {
        this.incomeRepository = incomeRepository;
    }

    public List<Income> findAll() {
        return incomeRepository.findAllByOrderByIncomeDateDescIdDesc();
    }

    public List<Income> findByMonth(int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        return incomeRepository.findByIncomeDateBetweenOrderByIncomeDateDescIdDesc(
                yearMonth.atDay(1),
                yearMonth.atEndOfMonth()
        );
    }

    public Income findById(Long id) {
        return incomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Income record not found (ID: " + id + ")."));
    }

    public BigDecimal getTotalIncome() {
        BigDecimal total = incomeRepository.sumAllAmounts();
        return total == null ? BigDecimal.ZERO : total;
    }

    public BigDecimal getMonthlyIncome(int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        return getIncomeBetween(yearMonth.atDay(1), yearMonth.atEndOfMonth());
    }

    public BigDecimal getIncomeBetween(LocalDate start, LocalDate end) {
        BigDecimal total = incomeRepository.sumAmountsBetween(start, end);
        return total == null ? BigDecimal.ZERO : total;
    }

    public List<Income> findRecentTop5() {
        return incomeRepository.findTop5ByOrderByIncomeDateDescIdDesc();
    }

    @Transactional
    public Income create(Income income) {
        income.setId(null);
        income.setSource(income.getSource().trim());
        if (income.getNotes() != null) {
            income.setNotes(income.getNotes().trim());
        }
        return incomeRepository.save(income);
    }

    @Transactional
    public Income update(Long id, Income updated) {
        Income existing = findById(id);
        existing.setSource(updated.getSource().trim());
        existing.setAmount(updated.getAmount());
        existing.setIncomeDate(updated.getIncomeDate());
        existing.setNotes(updated.getNotes() == null ? null : updated.getNotes().trim());
        return incomeRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Income existing = findById(id);
        incomeRepository.delete(existing);
    }
}
