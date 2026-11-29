package com.finance.models;

import java.math.BigDecimal;
import java.util.*;

public class Wallet {
    private final UUID id;
    private final UUID userId;

    private final Map<UUID, Category> categories = new HashMap<>();
    private final List<Transaction> transactions = new ArrayList<>();
    private final Map<UUID, Budget> budgets = new HashMap<>();

    public Wallet(UUID userId) {
        this(
                UUID.randomUUID(),
                userId,
                List.of(),
                List.of(),
                List.of()
        );
    }

    public Wallet(
            UUID id,
            UUID userId,
            List<Category> categories,
            List<Transaction> transactions,
            List<Budget> budgets
    ) {
        this.id = id;
        this.userId = userId;

        categories.forEach(this::addCategory);
        transactions.forEach(this::addTransaction);
        budgets.forEach(this::setBudget);
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public List<Category> getCategories() {
        return List.copyOf(categories.values());
    }

    public Optional<Category> getCategory(UUID categoryId) {
        return Optional.ofNullable(categories.get(categoryId));
    }

    public void addCategory(Category category) {
        validateCategoryUniqueness(category);

        categories.put(category.id(), category);
    }

    public void renameCategory(UUID id, String name) {
        final Category category = getCategory(id)
                .orElseThrow(() -> new IllegalArgumentException("Категория не найдена"));

        final Category renamedCategory = new Category(
                category.id(),
                name,
                category.type()
        );

        validateCategoryUniqueness(renamedCategory);

        categories.put(id, renamedCategory);
    }

    public void removeCategory(UUID categoryId) {
        if (!categories.containsKey(categoryId)) {
            throw new IllegalArgumentException("Категория не найдена");
        }

        boolean hasTransactions = transactions
                .stream()
                .anyMatch(transaction -> transaction.categoryId().equals(categoryId));

        if (hasTransactions) {
            throw new IllegalArgumentException("Нельзя удалить категорию, содержащую транзакции");
        }

        categories.remove(categoryId);
        budgets.remove(categoryId);
    }

    public List<Transaction> getTransactions() {
        return List.copyOf(transactions);
    }

    public void addTransaction(Transaction transaction) {
        Category category = getCategory(transaction.categoryId())
                .orElseThrow(() -> new NoSuchElementException("Категория не найдена"));

        if (category.type() != transaction.type()) {
            throw new IllegalArgumentException("Тип транзакции не соответствует типу категории");
        }

        transactions.add(transaction);
    }

    public List<Budget> getBudgets() {
        return List.copyOf(budgets.values());
    }

    public Optional<Budget> getBudget(UUID categoryId) {
        return Optional.ofNullable(budgets.get(categoryId));
    }

    public void setBudget(Budget budget) {
        Category category = getCategory(budget.categoryId())
                .orElseThrow(() -> new NoSuchElementException("Категория не найдена"));

        if (category.type() != TransactionType.EXPENSE) {
            throw new IllegalArgumentException("Бюджет можно установить только для категории расходов");
        }

        budgets.put(budget.categoryId(), budget);
    }

    public Budget updateBudget(UUID categoryId, BigDecimal limit) {
        if (!budgets.containsKey(categoryId)) {
            throw new IllegalArgumentException("Бюджет для данной категории не установлен");
        }

        final Budget budget = new Budget(categoryId, limit);

        budgets.put(categoryId, budget);

        return budget;
    }

    public void removeBudget(UUID categoryId) {
        if (!budgets.containsKey(categoryId)) {
            throw new IllegalArgumentException("Категория бюджета не найдена");
        }

        budgets.remove(categoryId);
    }

    public BigDecimal calculateBalance() {
        return transactions.stream()
                .map(transaction ->
                        transaction.type() == TransactionType.INCOME
                                ? transaction.amount()
                                : transaction.amount().negate()
                )
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calculateCategoryExpenses(UUID categoryId) {
        return transactions.stream()
                .filter(transaction -> transaction.type() == TransactionType.EXPENSE)
                .filter(transaction -> transaction.categoryId().equals(categoryId))
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isExpensesExceededIncome() {
        return calculateBalance().signum() < 0;
    }

    private void validateCategoryUniqueness(Category category) {
        final boolean isUnique = categories
                .values()
                .stream()
                .filter(existing -> !existing.id().equals(category.id()))
                .noneMatch(existing -> existing.name().equalsIgnoreCase(category.name()) && existing.type() == category.type());

        if (!isUnique) {
            throw new IllegalArgumentException("Категория с таким названием и типом уже существует");
        }
    }
}