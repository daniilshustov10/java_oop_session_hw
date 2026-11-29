package com.finance.repositories;

import com.finance.models.Wallet;
import com.finance.storage.Storage;

import java.util.*;

public class WalletRepository implements Repository<UUID, Wallet>, PersistentRepository {
    private final static String STORAGE_KEY = "wallets";

    private final Map<UUID, Wallet> wallets = new HashMap<>();
    private final Storage storage;

    public WalletRepository(Storage storage) {
        this.storage = storage;
    }

    @Override
    public Wallet create(Wallet wallet) {
        Objects.requireNonNull(wallet, "Кошелек не может быть null");

        final Wallet existingWallet = wallets.putIfAbsent(wallet.getUserId(), wallet);

        if (existingWallet != null) {
            throw new IllegalArgumentException("Кошелек уже существует");
        }

        return wallet;
    }

    @Override
    public Wallet update(Wallet wallet) {
        Objects.requireNonNull(wallet, "Кошелек не может быть null");

        final Wallet previousWallet = wallets.replace(wallet.getUserId(), wallet);

        if (previousWallet == null) {
            throw new NoSuchElementException("Кошелька для обновления не существует");
        }

        return wallet;
    }

    @Override
    public List<Wallet> getList() {
        return List.copyOf(wallets.values());
    }

    @Override
    public Optional<Wallet> get(UUID userId) {
        return Optional.ofNullable(wallets.get(userId));
    }

    @Override
    public void delete(UUID userId) {
        final Wallet removedWallet = wallets.remove(userId);

        if (removedWallet == null) {
            throw new NoSuchElementException("Кошелька для удаления не существует");
        }
    }

    @Override
    public void load() {
        final List<Wallet> loadedWalletList = storage.load(STORAGE_KEY, Wallet.class);
        final Map<UUID, Wallet> loadedWalletMap = new HashMap<>();

        loadedWalletList.forEach((Wallet wallet) -> {
            final Wallet existingWallet = loadedWalletMap.putIfAbsent(wallet.getUserId(), wallet);

            if (existingWallet != null) {
                throw new IllegalStateException("У пользователя кошелек уже существует");
            }
        });

        wallets.clear();
        wallets.putAll(loadedWalletMap);
    }

    @Override
    public void save() {
        storage.save(STORAGE_KEY, getList());
    }
}