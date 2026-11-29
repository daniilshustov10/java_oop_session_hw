package com.finance.cli.menu;

import com.finance.cli.ConsoleInputReader;

import java.util.ArrayList;
import java.util.List;

public abstract class Menu {
    private final String title;
    private final List<MenuItem> items = new ArrayList<>();
    private String exitTitle = "Назад";
    private boolean running;

    protected Menu(String title) {
        this.title = title;
    }

    protected final void add(String title, Runnable action) {
        items.add(new MenuItem(title, action));
    }

    protected final void add(Menu menu) {
        add(menu.title, menu::show);
    }

    protected final void setExitTitle(String exitTitle) {
        this.exitTitle = exitTitle;
    }

    public final void show() {
        running = true;

        while (running) {
            print();

            int choice = ConsoleInputReader.readInt("Выберите действие: ");

            try {
                if (choice == 0) {
                    onExit();
                    continue;
                }

                if (choice < 1 || choice > items.size()) {
                    System.out.println("Неизвестный пункт меню");
                    continue;
                }

                items.get(choice - 1).execute();

            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    protected void onExit() {
        close();
    }

    protected final void close() {
        running = false;
    }

    private void print() {
        System.out.printf(
                "%n========== %s ==========%n%n",
                title
        );

        for (int i = 0; i < items.size(); i++) {
            System.out.printf(
                    "%d. %s%n",
                    i + 1,
                    items.get(i).getTitle()
            );
        }

        System.out.printf("0. %s%n%n", exitTitle);
    }
}
