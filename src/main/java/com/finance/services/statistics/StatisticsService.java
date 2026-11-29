package com.finance.services.statistics;

import com.finance.dto.BudgetStatistics;
import com.finance.dto.CategoryStatistics;
import com.finance.dto.CommonStatistics;
import com.finance.models.TransactionType;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface StatisticsService {
    CommonStatistics getCommonStatistics(UUID userId);
    List<CategoryStatistics> getStatisticsByCategories(TransactionType type, UUID userId);
    List<CategoryStatistics> getStatisticsByCategories(Set<UUID> categoryIds, UUID userId);
    List<BudgetStatistics> getBudgetStatistics(UUID userId);
}
