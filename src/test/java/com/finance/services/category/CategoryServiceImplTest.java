package com.finance.services.category;

import com.finance.models.Category;
import com.finance.models.Transaction;
import com.finance.models.TransactionType;
import com.finance.models.Wallet;
import com.finance.repositories.Repository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoryServiceImplTest {

    private Repository<UUID, Wallet> walletRepository;
    private CategoryServiceImpl categoryService;
    private Wallet wallet;
    private UUID userId;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        walletRepository = mock(Repository.class);
        categoryService = new CategoryServiceImpl(walletRepository);

        userId = UUID.randomUUID();
        wallet = new Wallet(userId);

        when(walletRepository.get(userId))
                .thenReturn(Optional.of(wallet));
    }

    @Test
    void createShouldAddCategoryToWallet() {
        Category category = categoryService.create(
                "Продукты",
                TransactionType.EXPENSE,
                userId
        );

        assertEquals("Продукты", category.name());
        assertEquals(TransactionType.EXPENSE, category.type());
        assertEquals(1, wallet.getCategories().size());

        verify(walletRepository).update(wallet);
    }

    @Test
    void createShouldRejectDuplicateCategory() {
        categoryService.create(
                "Продукты",
                TransactionType.EXPENSE,
                userId
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> categoryService.create(
                        "продукты",
                        TransactionType.EXPENSE,
                        userId
                )
        );

        assertEquals(1, wallet.getCategories().size());
    }

    @Test
    void createShouldAllowSameNameForDifferentTypes() {
        categoryService.create(
                "Возврат",
                TransactionType.INCOME,
                userId
        );

        categoryService.create(
                "Возврат",
                TransactionType.EXPENSE,
                userId
        );

        assertEquals(2, wallet.getCategories().size());
    }

    @Test
    void getListShouldFilterByType() {
        categoryService.create(
                "Зарплата",
                TransactionType.INCOME,
                userId
        );

        categoryService.create(
                "Продукты",
                TransactionType.EXPENSE,
                userId
        );

        List<Category> result = categoryService.getList(
                userId,
                TransactionType.EXPENSE
        );

        assertEquals(1, result.size());
        assertEquals("Продукты", result.get(0).name());
    }

    @Test
    void renameShouldPreserveCategoryId() {
        Category category = categoryService.create(
                "Еда",
                TransactionType.EXPENSE,
                userId
        );

        categoryService.rename(
                category.id(),
                "Продукты",
                userId
        );

        Category renamed = wallet.getCategory(category.id())
                .orElseThrow();

        assertEquals(category.id(), renamed.id());
        assertEquals("Продукты", renamed.name());
    }

    @Test
    void deleteShouldRemoveUnusedCategory() {
        Category category = categoryService.create(
                "Продукты",
                TransactionType.EXPENSE,
                userId
        );

        categoryService.delete(category.id(), userId);

        assertTrue(wallet.getCategory(category.id()).isEmpty());
    }

    @Test
    void deleteShouldRejectCategoryWithTransactions() {
        Category category = categoryService.create(
                "Продукты",
                TransactionType.EXPENSE,
                userId
        );

        wallet.addTransaction(new Transaction(
                new BigDecimal("100"),
                TransactionType.EXPENSE,
                category.id()
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> categoryService.delete(category.id(), userId)
        );

        assertTrue(wallet.getCategory(category.id()).isPresent());
    }
}