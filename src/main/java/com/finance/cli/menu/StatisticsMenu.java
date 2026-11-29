package com.finance.cli.menu;

import com.finance.cli.ConsoleContext;
import com.finance.cli.ConsoleInputReader;
import com.finance.dto.BudgetStatistics;
import com.finance.dto.CategoryStatistics;
import com.finance.dto.CommonStatistics;
import com.finance.models.Category;
import com.finance.models.TransactionType;
import com.finance.models.User;
import com.finance.services.category.CategoryService;
import com.finance.services.statistics.StatisticsService;
import org.apache.commons.lang3.Validate;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class StatisticsMenu extends Menu {
    private final ConsoleContext context;
    private final StatisticsService statisticsService;
    private final CategoryService categoryService;

    public StatisticsMenu(ConsoleContext context, StatisticsService statisticsService, CategoryService categoryService) {
        super("Статистика");

        this.context = context;
        this.statisticsService = statisticsService;
        this.categoryService = categoryService;

        add("Общая статистика", this::showCommonStatistics);
        add("Доходы по категориям", this::showIncomeByCategories);
        add("Расходы по категориям", this::showExpenseByCategories);
        add("Статистика по выбранным категориям", this::showStatisticsByCategories);
        add("Остатки бюджетов", this::showBudgetRemaining);
    }

    private void showCommonStatistics() {
        System.out.println("=========== ОБЩАЯ СТАТИСТИКА ==============");

        final User currentUser = context.getCurrentUser();

        try {
            final CommonStatistics commonStatistics = statisticsService.getCommonStatistics(currentUser.id());

            System.out.printf(
                    "Общий доход - %s%n Общий расход - %s%n Текущий баланс - %s%n",
                    commonStatistics.totalIncome(),
                    commonStatistics.totalExpense(),
                    commonStatistics.balance()
            );
        } catch (Exception e) {
            System.out.println("При получении общей статистики произошла ошибка: " + e.getMessage());
        }
    }

    private void showIncomeByCategories() {
        showStatisticsByType(TransactionType.INCOME);
    }

    private void showExpenseByCategories() {
        showStatisticsByType(TransactionType.EXPENSE);
    }

    private void showStatisticsByCategories() {
        final User currentUser = context.getCurrentUser();

        try {
            final Set<UUID> categoryIds = selectCategories();

            if (categoryIds.isEmpty()) {
                return;
            }

            final List<CategoryStatistics> statistics = statisticsService.getStatisticsByCategories(categoryIds, currentUser.id());

            for (int i = 0; i < statistics.size(); i++) {
                final CategoryStatistics category = statistics.get(i);

                System.out.printf(
                        "%d. Категория - %s, тип - %s, сумма - %s%n",
                        i + 1,
                        category.categoryName(),
                        category.type().getTitle(),
                        category.totalAmount().toPlainString()
                );
            }
        } catch (Exception e) {
            System.out.println("При получении статистики по категориям произошла ошибка: " + e.getMessage());
        }
    }

    private void showBudgetRemaining() {
        try {
            final User currentUser = context.getCurrentUser();
            final List<BudgetStatistics> statistics = statisticsService.getBudgetStatistics(currentUser.id());

            if (statistics.isEmpty()) {
                System.out.println("Бюджеты отсутствуют");
                return;
            }

            for (int i = 0; i < statistics.size(); i++) {
                final BudgetStatistics budget = statistics.get(i);

                System.out.printf(
                        "%d. Категория - %s, лимит - %s, потрачено - %s, остаток - %s%n",
                        i + 1,
                        budget.categoryName(),
                        budget.limit().toPlainString(),
                        budget.spent().toPlainString(),
                        budget.remaining().toPlainString()
                );
            }
        } catch (Exception e) {
            System.out.println("При получении остатков бюджетов произошла ошибка: " + e.getMessage());
        }
    }

    private void showStatisticsByType(TransactionType type) {
        final User currentUser = context.getCurrentUser();

        try {
            final List<CategoryStatistics> statistics = statisticsService.getStatisticsByCategories(type, currentUser.id());

            if (statistics.isEmpty()) {
                System.out.println("Категории отсутствуют");
                return;
            }

            BigDecimal totalAmount = BigDecimal.ZERO;

            for (int i = 0; i < statistics.size(); i++) {
                final CategoryStatistics category = statistics.get(i);

                System.out.printf(
                        "%d. Категория - %s, сумма - %s%n",
                        i + 1,
                        category.categoryName(),
                        category.totalAmount().toPlainString()
                );

                totalAmount = totalAmount.add(category.totalAmount());
            }

            System.out.printf(
                    "%nОбщая сумма: %s%n",
                    totalAmount.toPlainString()
            );
        } catch (Exception e) {
            System.out.println("При получении статистики произошла ошибка: " + e.getMessage());
        }
    }

    private Set<UUID> selectCategories() {
        final User currentUser = context.getCurrentUser();
        final List<Category> categories = categoryService.getList(currentUser.id());

        if (categories.isEmpty()) {
            System.out.println("Категории отсутствуют");

            return Set.of();
        }

        System.out.println("\nДоступные категории:");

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

        while (true) {
            final String input = ConsoleInputReader.readString("Введите номера категорий через запятую: ").trim();

            if ("0".equals(input)) {
                return Set.of();
            }

            try {
                return parseSelectedCategories(input, categories);
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private Set<UUID> parseSelectedCategories(String input, List<Category> categories) {
        final Set<UUID> categoryIds = new LinkedHashSet<>();

        for (String value : input.split(",", -1)) {
            final int index;

            try {
                index = Integer.parseInt(value.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Номера категорий должны быть целыми числами");
            }

            Validate.inclusiveBetween(
                    1,
                    categories.size(),
                    index,
                    "Неизвестный номер категории: " + index
            );

            categoryIds.add(categories.get(index - 1).id());
        }

        return categoryIds;
    }
}
