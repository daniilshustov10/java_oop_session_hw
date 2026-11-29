package com.finance.repositories;

import com.finance.models.User;
import com.finance.storage.Storage;

import java.util.*;

public class UserRepository implements Repository<String, User>, PersistentRepository {
    private final static String STORAGE_KEY = "users";

    private final Map<String, User> users = new HashMap<>();
    private final Storage storage;

    public UserRepository(Storage storage) {
        this.storage = storage;
    }

    @Override
    public User create(User user) {
        Objects.requireNonNull(user, "Пользователь не может быть null");

        final User existingUser = users.putIfAbsent(user.login(), user);

        if (existingUser != null) {
            throw new IllegalArgumentException("Пользователь уже существует");
        }

        return user;
    }

    @Override
    public User update(User user) {
        Objects.requireNonNull(user, "Пользователь не может быть null");

        final User previousUser = users.replace(user.login(), user);

        if (previousUser == null) {
            throw new NoSuchElementException("Пользователя для обновления не существует");
        }

        return user;
    }

    @Override
    public List<User> getList() {
        return List.copyOf(users.values());
    }

    @Override
    public Optional<User> get(String login) {
        return Optional.ofNullable(users.get(login));
    }

    @Override
    public void delete(String login) {
        final User removedUser = users.remove(login);

        if (removedUser == null) {
            throw new NoSuchElementException("Пользователь для удаления не существует");
        }
    }

    @Override
    public void load() {
        final List<User> loadedUsersList = storage.load(STORAGE_KEY, User.class);
        final Map<String, User> loadedUsersMap = new HashMap<>();

        loadedUsersList.forEach((User user) -> {
            final User existingUser = loadedUsersMap.putIfAbsent(user.login(), user);

            if (existingUser != null) {
                throw new IllegalStateException("Пользователь с таким логином уже существует. Логин - " + existingUser.login());
            }
        });

        users.clear();
        users.putAll(loadedUsersMap);
    }

    @Override
    public void save() {
        storage.save(STORAGE_KEY, getList());
    }
}
