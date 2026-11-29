package com.finance.models;

import org.apache.commons.lang3.Validate;

import java.math.BigDecimal;
import java.util.UUID;

public record Budget(
        UUID categoryId,
        BigDecimal limit
) {
    public Budget {
        Validate.isTrue(
                limit.signum() > 0,
                "Лимит бюджета должен быть больше нуля"
        );
    }

    public BigDecimal calculateRemaining(BigDecimal spent) {
        return limit.subtract(spent);
    }

    public boolean isExceeded(BigDecimal spent) {
        return spent.compareTo(limit) > 0;
    }
}