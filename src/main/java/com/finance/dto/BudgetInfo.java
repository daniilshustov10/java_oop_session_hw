package com.finance.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record BudgetInfo(
        UUID categoryId,
        String categoryName,
        BigDecimal limit
) {
}
