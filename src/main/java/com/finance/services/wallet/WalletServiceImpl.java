package com.finance.services.wallet;

import com.finance.dto.TransactionInfo;
import com.finance.models.*;
import com.finance.repositories.Repository;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class WalletServiceImpl implements WalletService {
    private final Repository<UUID, Wallet> walletRepository;

    public WalletServiceImpl(Repository<UUID, Wallet> walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Override
    public Transaction addTransaction(TransactionType type, BigDecimal amount, UUID categoryId, UUID userId) {
        final Wallet wallet = getWallet(userId);
        final Transaction transaction = new Transaction(amount, type, categoryId);

        wallet.addTransaction(transaction);
        walletRepository.update(wallet);

        return transaction;
    }

    @Override
    public List<TransactionInfo> getTransactionInfoList(UUID userId) {
        final Wallet wallet = getWallet(userId);

        return wallet.getTransactions()
                .stream()
                .map(transaction -> {
                    final Category category = wallet
                            .getCategory(transaction.categoryId())
                            .orElseThrow(() -> new IllegalStateException("Категория транзакции не найдена"));

                    return new TransactionInfo(
                            transaction.id(),
                            transaction.amount(),
                            transaction.type(),
                            category.id(),
                            category.name(),
                            transaction.createdAt()
                    );
                })
                .sorted(Comparator.comparing(TransactionInfo::createdAt).reversed())
                .toList();
    }

    @Override
    public BigDecimal getBalance(UUID userId) {
        final Wallet wallet = getWallet(userId);

        return wallet.calculateBalance();
    }

    @Override
    public boolean isExpensesExceededIncome(UUID userId) {
        final Wallet wallet = getWallet(userId);

        return wallet.isExpensesExceededIncome();
    }

    private Wallet getWallet(UUID userId) {
        return walletRepository.get(userId)
                .orElseThrow(() -> new IllegalArgumentException("Кошелек пользователя не найден"));
    }
}
