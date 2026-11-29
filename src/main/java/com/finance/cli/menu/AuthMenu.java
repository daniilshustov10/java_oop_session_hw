package com.finance.cli.menu;

import com.finance.cli.ConsoleContext;
import com.finance.cli.ConsoleInputReader;
import com.finance.models.User;
import com.finance.services.auth.AuthService;
import org.apache.commons.lang3.Validate;

public final class AuthMenu extends Menu {
    private final ConsoleContext context;
    private final AuthService authService;

    public AuthMenu(ConsoleContext context, AuthService authService) {
        super("Авторизация");

        this.context = context;
        this.authService = authService;

        add("Зарегистрироваться", this::register);
        add("Войти", this::login);

        setExitTitle("Выход");
    }

    @Override
    protected void onExit() {
        context.setRunning(false);
        close();
    }

    private void register() {
        String login = ConsoleInputReader.readString("Введите логин: ");
        String password = ConsoleInputReader.readString("Введите пароль: ");
        String confirmation = ConsoleInputReader.readString("Повторите пароль: ");

        Validate.isTrue(password.equals(confirmation), "Пароли не совпадают");

        try {
            final User user = authService.register(login, password);

            context.setCurrentUser(user);

            System.out.println("Регистрация успешно завершена");

            close();
        } catch (Exception e) {
            System.out.println("При регистрации произошла ошибка: " + e.getMessage());
        }
    }

    private void login() {
        String login = ConsoleInputReader.readString("Введите логин: ");
        String password = ConsoleInputReader.readString("Введите пароль: ");

        try {
            final User user = authService.login(login, password);

            context.setCurrentUser(user);

            System.out.println("Вход успешно завершен");

            close();
        } catch (Exception e) {
            System.out.println("При входе произошла ошибка: " + e.getMessage());
        }
    }
}