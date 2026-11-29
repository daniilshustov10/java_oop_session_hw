package com.finance.services.category;

import com.finance.models.Category;
import com.finance.models.TransactionType;
import com.finance.models.Wallet;
import com.finance.repositories.Repository;
import org.apache.commons.lang3.Validate;

import java.util.List;
import java.util.UUID;

public class CategoryServiceImpl implements CategoryService {
    private final Repository<UUID, Wallet> walletRepository;

    public CategoryServiceImpl(Repository<UUID, Wallet> walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Override
    public Category create(String name, TransactionType type, UUID userId) {
        Validate.notBlank(name, "Название категории не может быть пустым");

        final Wallet wallet = getWallet(userId);
        final Category category = new Category(name, type);

        wallet.addCategory(category);
        walletRepository.update(wallet);

        return category;
    }

    @Override
    public List<Category> getList(UUID userId) {
        final Wallet wallet = getWallet(userId);

        return List.copyOf(wallet.getCategories());
    }

    @Override
    public List<Category> getList(UUID userId, TransactionType type) {
        return getList(userId)
                .stream()
                .filter((Category category) -> category.type().equals(type))
                .toList();
    }

    @Override
    public void rename(UUID id, String name, UUID userId) {
        Validate.notBlank(name, "Название категории не может быть пустым");

        final Wallet wallet = getWallet(userId);

        wallet.renameCategory(id, name);
        walletRepository.update(wallet);
    }

    @Override
    public void delete(UUID id, UUID userId) {
        final Wallet wallet = getWallet(userId);

        wallet.removeCategory(id);
        walletRepository.update(wallet);
    }

    private Wallet getWallet(UUID userId) {
        return walletRepository.get(userId)
                .orElseThrow(() -> new IllegalArgumentException("Кошелек пользователя не найден"));
    }
}
