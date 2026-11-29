package com.finance.cli.menu;

import com.finance.cli.ConsoleContext;
import com.finance.cli.ConsoleInputReader;
import com.finance.models.Category;
import com.finance.dto.TransactionInfo;
import com.finance.models.TransactionType;
import com.finance.models.User;
import com.finance.services.budget.BudgetService;
import com.finance.services.category.CategoryService;
import com.finance.services.wallet.WalletService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public final class FinanceMenu extends Menu {
    private final ConsoleContext context;
    private final WalletService walletService;
    private final CategoryService categoryService;
    private final BudgetService budgetService;

    public FinanceMenu(
            ConsoleContext context,
            WalletService walletService,
            CategoryService categoryService,
            BudgetService budgetService
    ) {
        super("Управление финансами");

        this.context = context;
        this.walletService = walletService;
        this.categoryService = categoryService;
        this.budgetService = budgetService;

        add("Добавить доход", this::addIncome);
        add("Добавить расход", this::addExpense);
        add("Посмотреть текущий баланс", this::showBalance);
        add("Посмотреть историю операций", this::showTransactionList);
    }

    private void addIncome() {
        addTransaction(TransactionType.INCOME);
    }

    private void addExpense() {
        addTransaction(TransactionType.EXPENSE);
    }

    private void showBalance() {
        final User currentUser = context.getCurrentUser();
        final BigDecimal balance = walletService.getBalance(currentUser.id());

        System.out.println("Текущий баланс - " + balance.toPlainString());
        System.out.println();
    }

    private void showTransactionList() {
        System.out.println("============= ИСТОРИЯ ОПЕРАЦИЙ ============");

        final User currentUser = context.getCurrentUser();

        try {
            final List<TransactionInfo> transactionInfoList = walletService.getTransactionInfoList(currentUser.id());

            for (int i = 0; i < transactionInfoList.size(); i++) {
                final TransactionInfo transactionInfo = transactionInfoList.get(i);

                System.out.printf(
                        "%d. Тип операции - %s, категория - %s, сумма - %s%n",
                        i + 1,
                        transactionInfo.type().getTitle(),
                        transactionInfo.categoryName(),
                        transactionInfo.amount().toPlainString()
                );
            }
        } catch (Exception e) {
            System.out.println("При получении истории операций произошла ошибка: " + e.getMessage());
        }
    }

    private void addTransaction(TransactionType type) {
        final User currentUser = context.getCurrentUser();
        final Optional<Category> selectedCategory = selectCategory(type);

        if (selectedCategory.isEmpty()) {
            return;
        }

        final Category category = selectedCategory.get();
        final BigDecimal amount = ConsoleInputReader.readBigDecimal("Введите сумму: ");

        try {
            walletService.addTransaction(type, amount, category.id(), currentUser.id());

            System.out.println("Операция успешно добавлена");

            if (type == TransactionType.EXPENSE) {
                showExpenseWarnings(category);
            }
        } catch (Exception e) {
            System.out.println("При добавлении операции произошла ошибка: " + e.getMessage());
        }
    }

    private Optional<Category> selectCategory(TransactionType type) {
        final User currentUser = context.getCurrentUser();
        final List<Category> categories = categoryService.getList(currentUser.id(), type);

        if (categories.isEmpty()) {
            System.out.println("Категории отсутствуют");

            return Optional.empty();
        }

        while (true) {
            System.out.println("\nВыберите категорию:");

            for (int i = 0; i < categories.size(); i++) {
                System.out.printf(
                        "%d. %s%n",
                        i + 1,
                        categories.get(i).name()
                );
            }

            System.out.println("0. Отмена");

            final int choice = ConsoleInputReader.readInt("Выберите категорию: ");

            if (choice == 0) {
                return Optional.empty();
            }

            if (choice >= 1 && choice <= categories.size()) {
                return Optional.of(categories.get(choice - 1));
            }

            System.out.println("Неизвестная категория");
        }
    }

    private void showExpenseWarnings(Category category) {
        final User currentUser = context.getCurrentUser();

        if (budgetService.isBudgetExceeded(category.id(), currentUser.id())) {
            System.out.printf(
                    "Внимание! Превышен лимит бюджета по категории \"%s\".%n",
                    category.name()
            );
        }

        if (walletService.isExpensesExceededIncome(currentUser.id())) {
            System.out.println("Внимание! Ваши расходы превысили доходы");
        }
    }
}