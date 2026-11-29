package com.finance.services.budget;

import com.finance.models.Budget;
import com.finance.dto.BudgetInfo;
import com.finance.models.Category;
import com.finance.models.Wallet;
import com.finance.repositories.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

public class BudgetServiceImpl implements BudgetService{
    private final Repository<UUID, Wallet> walletRepository;

    public BudgetServiceImpl(Repository<UUID, Wallet> walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Override
    public Budget create(UUID categoryId, BigDecimal limit, UUID userId) {
        final Wallet wallet = getWallet(userId);
        final Budget budget = new Budget(categoryId, limit);

        wallet.setBudget(budget);
        walletRepository.update(wallet);

        return budget;
    }

    @Override
    public void update(UUID categoryId, BigDecimal limit, UUID userId) {
        final Wallet wallet = getWallet(userId);

        wallet.updateBudget(categoryId, limit);
        walletRepository.update(wallet);
    }

    @Override
    public List<BudgetInfo> getInfoList(UUID userId) {
        final Wallet wallet = getWallet(userId);

        return wallet
                .getBudgets()
                .stream()
                .map((Budget budget) -> {
                    final Category category = wallet.getCategory(budget.categoryId())
                            .orElseThrow(() -> new NoSuchElementException("Не найдена категория бюджета"));

                    return new BudgetInfo(category.id(), category.name(), budget.limit());
                })
                .toList();
    }

    @Override
    public void delete(UUID categoryId, UUID userId) {
        final Wallet wallet = getWallet(userId);

        wallet.removeBudget(categoryId);
        walletRepository.update(wallet);
    }

    @Override
    public boolean isBudgetExceeded(UUID categoryId, UUID userId) {
        final Wallet wallet = getWallet(userId);

        return wallet.getBudget(categoryId)
                .map(budget -> {
                    final BigDecimal spent = wallet.calculateCategoryExpenses(categoryId);

                    return budget.isExceeded(spent);
                })
                .orElse(false);
    }

    private Wallet getWallet(UUID userId) {
        return walletRepository.get(userId)
                .orElseThrow(() -> new IllegalArgumentException("Кошелек пользователя не найден"));
    }
}
