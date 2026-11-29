package com.finance.services.wallet;

import com.finance.models.Transaction;
import com.finance.dto.TransactionInfo;
import com.finance.models.TransactionType;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface WalletService {
    Transaction addTransaction(TransactionType type, BigDecimal amount, UUID categoryId, UUID userId);
    List<TransactionInfo> getTransactionInfoList(UUID userId);
    BigDecimal getBalance(UUID userId);
    boolean isExpensesExceededIncome(UUID userId);
}
