package com.finance.services.statistics;

import com.finance.dto.BudgetStatistics;
import com.finance.dto.CategoryStatistics;
import com.finance.dto.CommonStatistics;
import com.finance.models.Category;
import com.finance.models.Transaction;
import com.finance.models.TransactionType;
import com.finance.models.Wallet;
import com.finance.repositories.Repository;
import org.apache.commons.lang3.Validate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class StatisticsServiceImpl implements StatisticsService {
    private final Repository<UUID, Wallet> walletRepository;

    public StatisticsServiceImpl(Repository<UUID, Wallet> walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Override
    public CommonStatistics getCommonStatistics(UUID userId) {
        final Wallet wallet = getWallet(userId);

        final Map<TransactionType, BigDecimal> totals =
                wallet
                        .getTransactions()
                        .stream()
                        .collect(Collectors.groupingBy(
                                Transaction::type,
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        Transaction::amount,
                                        BigDecimal::add
                                )
                        ));

        final BigDecimal totalIncome = totals.getOrDefault(
                TransactionType.INCOME,
                BigDecimal.ZERO
        );

        final BigDecimal totalExpense = totals.getOrDefault(
                TransactionType.EXPENSE,
                BigDecimal.ZERO
        );

        return new CommonStatistics(
                totalIncome,
                totalExpense,
                totalIncome.subtract(totalExpense)
        );
    }

    @Override
    public List<CategoryStatistics> getStatisticsByCategories(TransactionType type, UUID userId) {
        final Wallet wallet = getWallet(userId);

        final List<Category> categories = wallet
                .getCategories()
                .stream()
                .filter(category -> category.type() == type)
                .toList();

        return buildCategoryStatistics(wallet, categories);
    }

    @Override
    public List<CategoryStatistics> getStatisticsByCategories(Set<UUID> categoryIds, UUID userId) {
        Validate.notEmpty(
                categoryIds,
                "Необходимо выбрать хотя бы одну категорию"
        );

        final Wallet wallet = getWallet(userId);

        final List<Category> categories = categoryIds
                .stream()
                .map(categoryId -> wallet.getCategory(categoryId)
                        .orElseThrow(() -> new IllegalArgumentException("Категория не найдена: " + categoryId)))
                .toList();

        return buildCategoryStatistics(wallet, categories);
    }

    @Override
    public List<BudgetStatistics> getBudgetStatistics(UUID userId) {
        final Wallet wallet = getWallet(userId);
        final Map<UUID, BigDecimal> totals = calculateTotalsByCategory(wallet);

        return wallet
                .getBudgets()
                .stream()
                .map(budget -> {
                    final Category category = wallet.getCategory(budget.categoryId())
                            .orElseThrow(() -> new IllegalStateException("Категория бюджета не найдена"));

                    final BigDecimal spent = totals.getOrDefault(
                            budget.categoryId(),
                            BigDecimal.ZERO
                    );

                    return new BudgetStatistics(
                            budget.categoryId(),
                            category.name(),
                            budget.limit(),
                            spent,
                            budget.calculateRemaining(spent)
                    );
                })
                .toList();
    }

    private Map<UUID, BigDecimal> calculateTotalsByCategory(Wallet wallet) {
        return wallet
                .getTransactions()
                .stream()
                .collect(Collectors.groupingBy(
                        Transaction::categoryId,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Transaction::amount,
                                BigDecimal::add
                        )
                ));
    }

    private List<CategoryStatistics> buildCategoryStatistics(Wallet wallet, List<Category> categories) {
        final Map<UUID, BigDecimal> totals = calculateTotalsByCategory(wallet);

        return categories
                .stream()
                .map(category -> new CategoryStatistics(
                        category.id(),
                        category.name(),
                        category.type(),
                        totals.getOrDefault(
                                category.id(),
                                BigDecimal.ZERO
                        )
                ))
                .toList();
    }

    private Wallet getWallet(UUID userId) {
        return walletRepository.get(userId)
                .orElseThrow(() -> new IllegalArgumentException("Кошелек пользователя не найден"));
    }
}
