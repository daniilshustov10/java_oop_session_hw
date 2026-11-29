package com.finance.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record BudgetStatistics(
        UUID categoryId,
        String categoryName,
        BigDecimal limit,
        BigDecimal spent,
        BigDecimal remaining
) {
}