package com.smartbudget.repository;

import com.smartbudget.model.Income;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IncomeRepository extends JpaRepository<Income, Long> {

    List<Income> findAllByOrderByIncomeDateDescIdDesc();

    List<Income> findByIncomeDateBetweenOrderByIncomeDateDescIdDesc(LocalDate startDate, LocalDate endDate);

    List<Income> findTop5ByOrderByIncomeDateDescIdDesc();

    @Query("SELECT COALESCE(SUM(i.amount), 0) FROM Income i")
    BigDecimal sumAllAmounts();

    @Query("SELECT COALESCE(SUM(i.amount), 0) FROM Income i WHERE i.incomeDate BETWEEN :startDate AND :endDate")
    BigDecimal sumAmountsBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
