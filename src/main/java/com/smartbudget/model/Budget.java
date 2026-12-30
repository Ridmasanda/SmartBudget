package com.smartbudget.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Represents either an overall monthly budget (category == null, categoryKey == "ALL")
 * or a category-specific monthly budget.
 */
@Entity
@Table(
        name = "budgets",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_budget_period_category",
                columnNames = {"budget_year", "budget_month", "category_key"}
        )
)
public class Budget {

    public static final String OVERALL_KEY = "ALL";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Year is required")
    @Min(value = 2000, message = "Year must be 2000 or later")
    @Max(value = 2100, message = "Year must be 2100 or earlier")
    @Column(name = "budget_year", nullable = false)
    private Integer budgetYear;

    @NotNull(message = "Month is required")
    @Min(value = 1, message = "Month must be between 1 and 12")
    @Max(value = 12, message = "Month must be between 1 and 12")
    @Column(name = "budget_month", nullable = false)
    private Integer budgetMonth;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 30)
    private ExpenseCategory category;

    @Column(name = "category_key", nullable = false, length = 30)
    private String categoryKey = OVERALL_KEY;

    @NotNull(message = "Budget limit is required")
    @DecimalMin(value = "0.01", message = "Budget limit must be greater than 0")
    @Digits(integer = 13, fraction = 2, message = "Limit must have up to 13 digits and 2 decimal places")
    @Column(name = "limit_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal limitAmount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Budget() {
    }

    public Budget(Integer budgetYear, Integer budgetMonth, ExpenseCategory category, BigDecimal limitAmount) {
        this.budgetYear = budgetYear;
        this.budgetMonth = budgetMonth;
        this.category = category;
        this.limitAmount = limitAmount;
        syncCategoryKey();
    }

    @PrePersist
    protected void onCreate() {
        syncCategoryKey();
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        syncCategoryKey();
    }

    public void syncCategoryKey() {
        this.categoryKey = (this.category == null) ? OVERALL_KEY : this.category.name();
    }

    public boolean isOverall() {
        return this.category == null;
    }

    public String getCategoryLabel() {
        return this.category == null ? "Overall Monthly Budget" : this.category.getDisplayName();
    }

    public String getMonthLabel() {
        if (this.budgetMonth == null || this.budgetMonth < 1 || this.budgetMonth > 12) {
            return "";
        }
        return Month.of(this.budgetMonth).getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + this.budgetYear;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getBudgetYear() {
        return budgetYear;
    }

    public void setBudgetYear(Integer budgetYear) {
        this.budgetYear = budgetYear;
    }

    public Integer getBudgetMonth() {
        return budgetMonth;
    }

    public void setBudgetMonth(Integer budgetMonth) {
        this.budgetMonth = budgetMonth;
    }

    public ExpenseCategory getCategory() {
        return category;
    }

    public void setCategory(ExpenseCategory category) {
        this.category = category;
        syncCategoryKey();
    }

    public String getCategoryKey() {
        return categoryKey;
    }

    public void setCategoryKey(String categoryKey) {
        this.categoryKey = categoryKey;
    }

    public BigDecimal getLimitAmount() {
        return limitAmount;
    }

    public void setLimitAmount(BigDecimal limitAmount) {
        this.limitAmount = limitAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
