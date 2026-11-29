package com.finance.cli.menu;

import com.finance.cli.ConsoleContext;
import com.finance.cli.ConsoleInputReader;
import com.finance.models.Category;
import com.finance.models.TransactionType;
import com.finance.models.User;
import com.finance.services.category.CategoryService;

import java.util.List;
import java.util.Optional;

public final class CategoryMenu extends Menu {
    private final ConsoleContext context;
    private final CategoryService categoryService;

    public CategoryMenu(ConsoleContext context, CategoryService categoryService) {
        super("Управление категориями");

        this.context = context;
        this.categoryService = categoryService;

        add("Создать категорию", this::createCategory);
        add("Посмотреть все категории", this::showCategoryList);
        add("Посмотреть категории доходов", this::showIncomeCategoryList);
        add("Посмотреть категории расходов", this::showExpenseCategoryList);
        add("Переименовать категорию", this::renameCategory);
        add("Удалить категорию", this::deleteCategory);
    }

    private void createCategory() {
        final User currentUser = context.getCurrentUser();
        final String name = ConsoleInputReader.readString("Введите название категории: ");
        final Optional<TransactionType> type = selectCategoryType();

        if (type.isEmpty()) {
            return;
        }

        try {
            categoryService.create(name, type.get(), currentUser.id());

            System.out.println("Категория успешно создана");
        } catch (Exception e) {
            System.out.println("При создании категории произошла ошибка: " + e.getMessage());
        }
    }

    private void showCategoryList() {
        System.out.println("=========== ВСЕ КАТЕГОРИИ =============");

        final User currentUser = context.getCurrentUser();

        categoryService.
                getList(currentUser.id())
                .forEach((Category category) -> System.out.println("Тип категории: " + category.type().getTitle() + ". Название: " + category.name()));
    }

    private void showIncomeCategoryList() {
        System.out.println("=========== КАТЕГОРИИ ДОХОДОВ =============");

        final User currentUser = context.getCurrentUser();

        categoryService
                .getList(currentUser.id(), TransactionType.INCOME)
                .forEach((Category category) -> System.out.println(category.name()));
    }

    private void showExpenseCategoryList() {
        System.out.println("=========== КАТЕГОРИИ РАСХОДОВ =============");

        final User currentUser = context.getCurrentUser();

        categoryService
                .getList(currentUser.id(), TransactionType.EXPENSE)
                .forEach((Category category) -> System.out.println(category.name()));
    }

    private void renameCategory() {
        System.out.println("=========== ПЕРЕИМЕНОВАНИЕ КАТЕГОРИИ =============");

        final User currentUser = context.getCurrentUser();
        final Optional<Category> selectedCategory = selectCategory();

        if (selectedCategory.isEmpty()) {
            return;
        }

        final Category category = selectedCategory.get();
        final String newName = ConsoleInputReader.readString("Введите новое название категории: ");

        try {
            categoryService.rename(category.id(), newName, currentUser.id());

            System.out.printf(
                    "Категория \"%s\" успешно переименована в \"%s\"%n",
                    category.name(),
                    newName
            );
        } catch (Exception e) {
            System.out.println("При переименовании категории произошла ошибка: " + e.getMessage());
        }
    }

    private void deleteCategory() {
        System.out.println("=========== УДАЛЕНИЕ КАТЕГОРИИ =============");

        final User currentUser = context.getCurrentUser();
        final Optional<Category> selectedCategory = selectCategory();

        if (selectedCategory.isEmpty()) {
            return;
        }

        final Category category = selectedCategory.get();

        try {
            categoryService.delete(category.id(), currentUser.id());

            System.out.println("Категория успешно удалена");
        } catch (Exception e) {
            System.out.println("При удалении категории произошла ошибка: " + e.getMessage());
        }
    }

    private Optional<TransactionType> selectCategoryType() {
        while (true) {
            System.out.println("""
                Выберите тип категории:
                1. Доход
                2. Расход
                0. Отмена
            """);

            String command = ConsoleInputReader.readString("Тип категории:");

            switch (command) {
                case "1" -> { return Optional.of(TransactionType.INCOME); }
                case "2" -> { return Optional.of(TransactionType.EXPENSE); }
                case "0" -> { return Optional.empty(); }
                default -> System.out.println("Вы ввели неверное действие. Попробуйте еще раз");
            }
        }
    }

    private Optional<Category> selectCategory() {
        final User currentUser = context.getCurrentUser();
        final List<Category> categories = categoryService.getList(currentUser.id());

        if (categories.isEmpty()) {
            System.out.println("Категории отсутствуют");

            return Optional.empty();
        }

        while (true) {
            System.out.println("\nВыберите категорию:");

            for (int i = 0; i < categories.size(); i++) {
                final Category category = categories.get(i);

                System.out.printf(
                        "%d. %s (%s)%n",
                        i + 1,
                        category.name(),
                        category.type().getTitle()
                );
            }

            System.out.println("0. Отмена");

            final int choice = ConsoleInputReader.readInt(
                    "Выберите категорию: "
            );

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