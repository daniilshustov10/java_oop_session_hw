package com.finance.models;

import org.apache.commons.lang3.Validate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record Transaction(
        UUID id,
        BigDecimal amount,
        TransactionType type,
        UUID categoryId,
        LocalDateTime createdAt
) {

    public Transaction {
        Validate.isTrue(
                amount.signum() > 0,
                "Сумма транзакции должна быть больше нуля"
        );
    }

    public Transaction(
            BigDecimal amount,
            TransactionType type,
            UUID categoryId
    ) {
        this(
                UUID.randomUUID(),
                amount,
                type,
                categoryId,
                LocalDateTime.now()
        );
    }
}
