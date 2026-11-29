package com.finance.cli.menu;

import com.finance.cli.ConsoleContext;

public class MainMenu extends Menu {
    private final ConsoleContext context;

    public MainMenu(
            ConsoleContext context,
            CategoryMenu categoryMenu,
            BudgetMenu budgetMenu,
            FinanceMenu financeMenu,
            StatisticsMenu statisticsMenu
    ) {
        super("Главное меню");

        this.context = context;

        add(categoryMenu);
        add(budgetMenu);
        add(financeMenu);
        add(statisticsMenu);
        add("Выйти из аккаунта", this::logout);

        setExitTitle("Выход");
    }

    @Override
    protected void onExit() {
        context.setRunning(false);
        close();
    }

    private void logout() {
        context.setCurrentUser(null);
        close();
    }
}
