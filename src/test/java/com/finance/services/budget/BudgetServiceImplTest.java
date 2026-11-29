package com.finance.services.budget;

import com.finance.dto.BudgetInfo;
import com.finance.models.Budget;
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

class BudgetServiceImplTest {

    private Repository<UUID, Wallet> walletRepository;
    private BudgetServiceImpl budgetService;
    private Wallet wallet;
    private UUID userId;
    private Category expenseCategory;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        walletRepository = mock(Repository.class);
        budgetService = new BudgetServiceImpl(walletRepository);

        userId = UUID.randomUUID();
        wallet = new Wallet(userId);

        expenseCategory = new Category(
                "Продукты",
                TransactionType.EXPENSE
        );

        wallet.addCategory(expenseCategory);

        when(walletRepository.get(userId))
                .thenReturn(Optional.of(wallet));
    }

    @Test
    void createShouldAddBudget() {
        Budget budget = budgetService.create(
                expenseCategory.id(),
                new BigDecimal("5000"),
                userId
        );

        assertEquals(expenseCategory.id(), budget.categoryId());
        assertEquals(
                new BigDecimal("5000"),
                budget.limit()
        );

        assertTrue(wallet.getBudget(expenseCategory.id()).isPresent());
        verify(walletRepository).update(wallet);
    }

    @Test
    void createShouldRejectIncomeCategory() {
        Category incomeCategory = new Category(
                "Зарплата",
                TransactionType.INCOME
        );
        wallet.addCategory(incomeCategory);

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.create(
                        incomeCategory.id(),
                        new BigDecimal("5000"),
                        userId
                )
        );

        verify(walletRepository, never()).update(any());
    }

    @Test
    void createShouldRejectZeroLimit() {
        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.create(
                        expenseCategory.id(),
                        BigDecimal.ZERO,
                        userId
                )
        );
    }

    @Test
    void updateShouldChangeBudgetLimit() {
        budgetService.create(
                expenseCategory.id(),
                new BigDecimal("5000"),
                userId
        );

        budgetService.update(
                expenseCategory.id(),
                new BigDecimal("8000"),
                userId
        );

        Budget updated = wallet.getBudget(expenseCategory.id())
                .orElseThrow();

        assertEquals(
                new BigDecimal("8000"),
                updated.limit()
        );
    }

    @Test
    void getInfoListShouldIncludeCategoryName() {
        budgetService.create(
                expenseCategory.id(),
                new BigDecimal("5000"),
                userId
        );

        List<BudgetInfo> result = budgetService.getInfoList(userId);

        assertEquals(1, result.size());
        assertEquals("Продукты", result.get(0).categoryName());
        assertEquals(
                new BigDecimal("5000"),
                result.get(0).limit()
        );
    }

    @Test
    void isBudgetExceededShouldReturnTrueWhenOverLimit() {
        budgetService.create(
                expenseCategory.id(),
                new BigDecimal("5000"),
                userId
        );

        wallet.addTransaction(new Transaction(
                new BigDecimal("6000"),
                TransactionType.EXPENSE,
                expenseCategory.id()
        ));

        assertTrue(budgetService.isBudgetExceeded(
                expenseCategory.id(),
                userId
        ));
    }

    @Test
    void isBudgetExceededShouldReturnFalseAtExactLimit() {
        budgetService.create(
                expenseCategory.id(),
                new BigDecimal("5000"),
                userId
        );

        wallet.addTransaction(new Transaction(
                new BigDecimal("5000"),
                TransactionType.EXPENSE,
                expenseCategory.id()
        ));

        assertFalse(budgetService.isBudgetExceeded(
                expenseCategory.id(),
                userId
        ));
    }

    @Test
    void isBudgetExceededShouldReturnFalseWithoutBudget() {
        assertFalse(budgetService.isBudgetExceeded(
                expenseCategory.id(),
                userId
        ));
    }

    @Test
    void deleteShouldRemoveBudget() {
        budgetService.create(
                expenseCategory.id(),
                new BigDecimal("5000"),
                userId
        );

        budgetService.delete(expenseCategory.id(), userId);

        assertTrue(wallet.getBudget(expenseCategory.id()).isEmpty());
    }
}