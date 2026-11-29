package com.finance.services.auth;

import com.finance.models.User;
import com.finance.models.Wallet;
import com.finance.repositories.Repository;
import com.finance.services.passwordencode.PasswordEncodeService;
import org.apache.commons.lang3.Validate;

import java.util.NoSuchElementException;
import java.util.UUID;

public class AuthServiceImpl implements AuthService {
    private final Repository<String, User> userRepository;
    private final Repository<UUID, Wallet> walletRepository;
    private final PasswordEncodeService passwordEncodeService;

    public AuthServiceImpl(
            Repository<String, User> userRepository,
            Repository<UUID, Wallet> walletRepository,
            PasswordEncodeService passwordEncodeService
    ) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.passwordEncodeService = passwordEncodeService;
    }

    @Override
    public User register(String login, String password) {
        validateLogin(login);
        validatePassword(password);

        final String passwordHash = passwordEncodeService.encode(password);
        final User user = new User(login, passwordHash);
        final Wallet wallet = new Wallet(user.id());

        userRepository.create(user);
        walletRepository.create(wallet);

        return user;
    }

    @Override
    public User login(String login, String password) {
        validateLogin(login);
        validatePassword(password);

        final User user = userRepository.get(login)
                .orElseThrow(() -> new NoSuchElementException("Пользователя с таким логином не существует"));

        final boolean isPasswordCorrect = passwordEncodeService.match(password, user.passwordHash());

        if (!isPasswordCorrect) {
            throw new IllegalArgumentException("Неверный пароль");
        }

        return user;
    }

    private void validateLogin(String login) {
        Validate.notBlank(
                login,
                "Логин не может быть пустым"
        );

        Validate.inclusiveBetween(
                3,
                30,
                login.length(),
                "Логин должен содержать от 3 до 30 символов"
        );

        Validate.matchesPattern(
                login,
                "^[a-zA-Z0-9_]+$",
                "Логин может содержать только латинские буквы, цифры и подчёркивание (_)"
        );
    }

    private void validatePassword(String password) {
        Validate.notBlank(
                password,
                "Пароль не может быть пустым"
        );

        Validate.isTrue(
                password.codePointCount(0, password.length()) >= 6,
                "Пароль должен содержать минимум 6 символов"
        );
    }
}
