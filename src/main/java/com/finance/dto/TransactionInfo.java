package com.finance.dto;

import com.finance.models.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransactionInfo(
        UUID id,
        BigDecimal amount,
        TransactionType type,
        UUID categoryId,
        String categoryName,
        LocalDateTime createdAt
) {
}