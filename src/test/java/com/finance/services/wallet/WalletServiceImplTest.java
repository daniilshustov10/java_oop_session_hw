package com.finance.services.wallet;

import com.finance.dto.TransactionInfo;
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

class WalletServiceImplTest {

    private Repository<UUID, Wallet> walletRepository;
    private WalletServiceImpl walletService;
    private UUID userId;
    private Wallet wallet;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        walletRepository = mock(Repository.class);
        walletService = new WalletServiceImpl(walletRepository);

        userId = UUID.randomUUID();
        wallet = new Wallet(userId);

        when(walletRepository.get(userId))
                .thenReturn(Optional.of(wallet));
    }

    @Test
    void addTransactionShouldSaveIncome() {
        Category category = new Category(
                "Зарплата",
                TransactionType.INCOME
        );
        wallet.addCategory(category);

        Transaction transaction = walletService.addTransaction(
                TransactionType.INCOME,
                new BigDecimal("50000"),
                category.id(),
                userId
        );

        assertEquals(new BigDecimal("50000"), transaction.amount());
        assertEquals(TransactionType.INCOME, transaction.type());
        assertEquals(1, wallet.getTransactions().size());

        verify(walletRepository).update(wallet);
    }

    @Test
    void addTransactionShouldRejectWrongCategoryType() {
        Category category = new Category(
                "Продукты",
                TransactionType.EXPENSE
        );
        wallet.addCategory(category);

        assertThrows(
                IllegalArgumentException.class,
                () -> walletService.addTransaction(
                        TransactionType.INCOME,
                        new BigDecimal("1000"),
                        category.id(),
                        userId
                )
        );

        assertTrue(wallet.getTransactions().isEmpty());
        verify(walletRepository, never()).update(any());
    }

    @Test
    void getBalanceShouldSubtractExpensesFromIncome() {
        Category income = new Category(
                "Зарплата",
                TransactionType.INCOME
        );
        Category expense = new Category(
                "Продукты",
                TransactionType.EXPENSE
        );

        wallet.addCategory(income);
        wallet.addCategory(expense);

        wallet.addTransaction(new Transaction(
                new BigDecimal("50000"),
                TransactionType.INCOME,
                income.id()
        ));

        wallet.addTransaction(new Transaction(
                new BigDecimal("12000"),
                TransactionType.EXPENSE,
                expense.id()
        ));

        assertEquals(
                0,
                walletService.getBalance(userId)
                        .compareTo(new BigDecimal("38000"))
        );
    }

    @Test
    void isExpensesExceededIncomeShouldReturnTrue() {
        Category expense = new Category(
                "Продукты",
                TransactionType.EXPENSE
        );
        wallet.addCategory(expense);

        wallet.addTransaction(new Transaction(
                new BigDecimal("1000"),
                TransactionType.EXPENSE,
                expense.id()
        ));

        assertTrue(walletService.isExpensesExceededIncome(userId));
    }

    @Test
    void isExpensesExceededIncomeShouldReturnFalseForEmptyWallet() {
        assertFalse(walletService.isExpensesExceededIncome(userId));
    }

    @Test
    void getTransactionInfoListShouldContainCategoryName() {
        Category category = new Category(
                "Продукты",
                TransactionType.EXPENSE
        );

        wallet.addCategory(category);
        wallet.addTransaction(new Transaction(
                new BigDecimal("1500"),
                TransactionType.EXPENSE,
                category.id()
        ));

        List<TransactionInfo> result =
                walletService.getTransactionInfoList(userId);

        assertEquals(1, result.size());
        assertEquals("Продукты", result.get(0).categoryName());
        assertEquals(
                new BigDecimal("1500"),
                result.get(0).amount()
        );
    }

    @Test
    void getBalanceShouldRejectUnknownWallet() {
        UUID unknownId = UUID.randomUUID();

        assertThrows(
                IllegalArgumentException.class,
                () -> walletService.getBalance(unknownId)
        );
    }
}