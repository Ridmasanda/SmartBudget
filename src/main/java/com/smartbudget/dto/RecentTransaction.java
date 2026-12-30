package com.smartbudget.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecentTransaction(
        String type,
        String title,
        String categoryLabel,
        String badgeColor,
        BigDecimal amount,
        LocalDate date,
        String editUrl
) {
    public boolean isIncome() {
        return "INCOME".equals(type);
    }
}
