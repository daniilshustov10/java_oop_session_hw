package com.finance.dto;

import com.finance.models.TransactionType;

import java.math.BigDecimal;
import java.util.UUID;

public record CategoryStatistics(
        UUID categoryId,
        String categoryName,
        TransactionType type,
        BigDecimal totalAmount
) {
}
