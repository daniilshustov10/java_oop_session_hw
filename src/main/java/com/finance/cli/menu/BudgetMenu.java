package com.finance.cli.menu;

import com.finance.cli.ConsoleContext;
import com.finance.cli.ConsoleInputReader;
import com.finance.dto.BudgetInfo;
import com.finance.models.Category;
import com.finance.models.TransactionType;
import com.finance.models.User;
import com.finance.services.budget.BudgetService;
import com.finance.services.category.CategoryService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public final class BudgetMenu extends Menu {
    private final ConsoleContext context;
    private final BudgetService budgetService;
    private final CategoryService categoryService;

    public BudgetMenu(ConsoleContext context, BudgetService budgetService, CategoryService categoryService) {
        super("Управление бюджетами");

        this.context = context;
        this.budgetService = budgetService;
        this.categoryService = categoryService;

        add("Установить бюджет", this::createBudget);
        add("Изменить бюджет", this::changeBudget);
        add("Посмотреть все бюджеты", this::showBudgetList);
        add("Удалить бюджет", this::deleteBudget);
    }

    private void createBudget() {
        final User currenUser = context.getCurrentUser();
        final Optional<Category> selectedCategory = selectExpenseCategory();

        if (selectedCategory.isEmpty()) {
            return;
        }

        final Category category = selectedCategory.get();

        final BigDecimal limit = ConsoleInputReader.readBigDecimal("Введите лимит бюджета: ");

        try {
            budgetService.create(category.id(), limit, currenUser.id());

            System.out.println("Бюджет успешно установлен");
        } catch (Exception e) {
            System.out.println("При установлении бюжета произошла ошибка: " + e.getMessage());
        }
    }

    private void changeBudget() {
        final User currenUser = context.getCurrentUser();
        final Optional<Category> selectedCategory = selectExpenseCategory();

        if (selectedCategory.isEmpty()) {
            return;
        }

        final Category category = selectedCategory.get();

        final BigDecimal limit = ConsoleInputReader.readBigDecimal("Введите новый лимит бюджета: ");

        try {
            budgetService.update(category.id(), limit, currenUser.id());

            System.out.println("Бюджет успешно изменен");
        } catch (Exception e) {
            System.out.println("При изменении бюжета произошла ошибка: " + e.getMessage());
        }
    }

    private void showBudgetList() {
        final User currenUser = context.getCurrentUser();

        System.out.println("================== СПИСОК БЮДЖЕТОВ ================");

        try {
            final List<BudgetInfo> budgetInfoList = budgetService.getInfoList(currenUser.id());

            for (int i = 0; i < budgetInfoList.size(); i++) {
                final BudgetInfo budgetInfo = budgetInfoList.get(i);

                System.out.printf(
                        "%d. Категория - %s, лимит - %s%n",
                        i + 1,
                        budgetInfo.categoryName(),
                        budgetInfo.limit().toPlainString()
                );
            }
        } catch (Exception e) {
            System.out.println("При получении списка бюджетов произошла ошибка: " + e.getMessage());
        }
    }

    private void deleteBudget() {
        final User currenUser = context.getCurrentUser();
        final Optional<Category> selectedCategory = selectExpenseCategory();

        if (selectedCategory.isEmpty()) {
            return;
        }

        final Category category = selectedCategory.get();

        try {
            budgetService.delete(category.id(), currenUser.id());

            System.out.println("Бюджет успешно удален");
        } catch (Exception e) {
            System.out.println("При удалении бюжета произошла ошибка: " + e.getMessage());
        }
    }

    private Optional<Category> selectExpenseCategory() {
        final User currentUser = context.getCurrentUser();
        final List<Category> categories = categoryService.getList(currentUser.id(), TransactionType.EXPENSE);

        if (categories.isEmpty()) {
            System.out.println("Категории расходов отсутствуют");

            return Optional.empty();
        }

        while (true) {
            System.out.println("\nВыберите категорию расходов:");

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
}
