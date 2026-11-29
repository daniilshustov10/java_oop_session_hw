package com.finance.services.statistics;

import com.finance.dto.BudgetStatistics;
import com.finance.dto.CategoryStatistics;
import com.finance.dto.CommonStatistics;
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
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StatisticsServiceImplTest {

    private Repository<UUID, Wallet> walletRepository;
    private StatisticsServiceImpl statisticsService;

    private UUID userId;
    private Wallet wallet;

    private Category salaryCategory;
    private Category foodCategory;
    private Category entertainmentCategory;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        walletRepository = mock(Repository.class);
        statisticsService = new StatisticsServiceImpl(walletRepository);

        userId = UUID.randomUUID();
        wallet = new Wallet(userId);

        salaryCategory = new Category(
                "Зарплата",
                TransactionType.INCOME
        );

        foodCategory = new Category(
                "Продукты",
                TransactionType.EXPENSE
        );

        entertainmentCategory = new Category(
                "Развлечения",
                TransactionType.EXPENSE
        );

        wallet.addCategory(salaryCategory);
        wallet.addCategory(foodCategory);
        wallet.addCategory(entertainmentCategory);

        wallet.addTransaction(new Transaction(
                new BigDecimal("60000"),
                TransactionType.INCOME,
                salaryCategory.id()
        ));

        wallet.addTransaction(new Transaction(
                new BigDecimal("1800"),
                TransactionType.EXPENSE,
                foodCategory.id()
        ));

        wallet.addTransaction(new Transaction(
                new BigDecimal("2000"),
                TransactionType.EXPENSE,
                entertainmentCategory.id()
        ));

        wallet.setBudget(new Budget(
                foodCategory.id(),
                new BigDecimal("5000")
        ));

        wallet.setBudget(new Budget(
                entertainmentCategory.id(),
                new BigDecimal("1500")
        ));

        when(walletRepository.get(userId))
                .thenReturn(Optional.of(wallet));
    }

    @Test
    void getCommonStatisticsShouldCalculateTotals() {
        CommonStatistics result =
                statisticsService.getCommonStatistics(userId);

        assertEquals(
                new BigDecimal("60000"),
                result.totalIncome()
        );

        assertEquals(
                new BigDecimal("3800"),
                result.totalExpense()
        );

        assertEquals(
                new BigDecimal("56200"),
                result.balance()
        );
    }

    @Test
    void getStatisticsByCategoriesShouldReturnOnlyIncome() {
        List<CategoryStatistics> result =
                statisticsService.getStatisticsByCategories(
                        TransactionType.INCOME,
                        userId
                );

        assertEquals(1, result.size());
        assertEquals("Зарплата", result.get(0).categoryName());
        assertEquals(
                new BigDecimal("60000"),
                result.get(0).totalAmount()
        );
    }

    @Test
    void getStatisticsByCategoriesShouldReturnExpenses() {
        List<CategoryStatistics> result =
                statisticsService.getStatisticsByCategories(
                        TransactionType.EXPENSE,
                        userId
                );

        assertEquals(2, result.size());

        BigDecimal total = result.stream()
                .map(CategoryStatistics::totalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertEquals(new BigDecimal("3800"), total);
    }

    @Test
    void getStatisticsByCategoriesShouldFilterSelectedCategories() {
        Set<UUID> categoryIds = Set.of(
                salaryCategory.id(),
                foodCategory.id()
        );

        List<CategoryStatistics> result =
                statisticsService.getStatisticsByCategories(
                        categoryIds,
                        userId
                );

        assertEquals(2, result.size());

        assertTrue(result.stream().anyMatch(statistics ->
                statistics.categoryName().equals("Зарплата")
        ));

        assertTrue(result.stream().anyMatch(statistics ->
                statistics.categoryName().equals("Продукты")
        ));

        assertFalse(result.stream().anyMatch(statistics ->
                statistics.categoryName().equals("Развлечения")
        ));
    }

    @Test
    void getStatisticsByCategoriesShouldRejectUnknownCategory() {
        Set<UUID> categoryIds = Set.of(UUID.randomUUID());

        assertThrows(
                IllegalArgumentException.class,
                () -> statisticsService.getStatisticsByCategories(
                        categoryIds,
                        userId
                )
        );
    }

    @Test
    void getStatisticsByCategoriesShouldRejectEmptySelection() {
        assertThrows(
                IllegalArgumentException.class,
                () -> statisticsService.getStatisticsByCategories(
                        Set.of(),
                        userId
                )
        );
    }

    @Test
    void getBudgetStatisticsShouldCalculateRemainingAmount() {
        List<BudgetStatistics> result =
                statisticsService.getBudgetStatistics(userId);

        assertEquals(2, result.size());

        BudgetStatistics food = result.stream()
                .filter(statistics ->
                        statistics.categoryId().equals(foodCategory.id()))
                .findFirst()
                .orElseThrow();

        assertEquals(
                new BigDecimal("5000"),
                food.limit()
        );

        assertEquals(
                new BigDecimal("1800"),
                food.spent()
        );

        assertEquals(
                new BigDecimal("3200"),
                food.remaining()
        );
    }

    @Test
    void getBudgetStatisticsShouldAllowNegativeRemaining() {
        List<BudgetStatistics> result =
                statisticsService.getBudgetStatistics(userId);

        BudgetStatistics entertainment = result.stream()
                .filter(statistics ->
                        statistics.categoryId()
                                .equals(entertainmentCategory.id()))
                .findFirst()
                .orElseThrow();

        assertEquals(
                new BigDecimal("-500"),
                entertainment.remaining()
        );
    }

    @Test
    void getCommonStatisticsShouldRejectUnknownWallet() {
        assertThrows(
                IllegalArgumentException.class,
                () -> statisticsService.getCommonStatistics(
                        UUID.randomUUID()
                )
        );
    }
}