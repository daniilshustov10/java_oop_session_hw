package com.finance.dto;

import java.math.BigDecimal;

public record CommonStatistics(
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal balance
) {
}