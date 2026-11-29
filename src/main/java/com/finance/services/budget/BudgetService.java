package com.finance.services.budget;

import com.finance.models.Budget;
import com.finance.dto.BudgetInfo;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface BudgetService {
    Budget create(UUID categoryId, BigDecimal limit, UUID userId);
    List<BudgetInfo> getInfoList(UUID userId);
    void update(UUID categoryId, BigDecimal limit, UUID userId);
    void delete(UUID categoryId, UUID userId);
    boolean isBudgetExceeded(UUID categoryId, UUID userId);
}
