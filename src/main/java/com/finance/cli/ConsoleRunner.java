package com.finance.cli;

import com.finance.app.ApplicationRunner;
import com.finance.cli.menu.*;
import com.finance.services.auth.AuthService;
import com.finance.services.budget.BudgetService;
import com.finance.services.category.CategoryService;
import com.finance.services.statistics.StatisticsService;
import com.finance.services.wallet.WalletService;

public class ConsoleRunner implements ApplicationRunner {
    private final ConsoleContext context = new ConsoleContext();

    private final AuthMenu authMenu;
    private final MainMenu mainMenu;

    public ConsoleRunner(
            AuthService authService,
            CategoryService categoryService,
            BudgetService budgetService,
            WalletService walletService,
            StatisticsService statisticsService
    ) {
        final CategoryMenu categoryMenu = new CategoryMenu(context, categoryService);
        final BudgetMenu budgetMenu = new BudgetMenu(context, budgetService, categoryService);
        final FinanceMenu financeMenu = new FinanceMenu(context, walletService, categoryService, budgetService);
        final StatisticsMenu statisticsMenu = new StatisticsMenu(context, statisticsService, categoryService);

        this.authMenu = new AuthMenu(context, authService);
        this.mainMenu = new MainMenu(context, categoryMenu, budgetMenu, financeMenu, statisticsMenu);
    }

    @Override
    public void start() {
        System.out.println("===================== ПРИЛОЖЕНИЕ ДЛЯ УПРАВЛЕНИЯ ФИНАНСАМИ =======================");

        while (context.isRunning()) {
            if (context.getCurrentUser() == null) {
                authMenu.show();
            } else {
                mainMenu.show();
            }
        }
    }
}
