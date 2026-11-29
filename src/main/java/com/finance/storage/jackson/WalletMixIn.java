package com.finance.storage.jackson;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.finance.models.Budget;
import com.finance.models.Category;
import com.finance.models.Transaction;

import java.util.List;
import java.util.UUID;

public abstract class WalletMixIn {

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public WalletMixIn(
            @JsonProperty("id") UUID id,
            @JsonProperty("userId") UUID userId,
            @JsonProperty("categories") List<Category> categories,
            @JsonProperty("transactions") List<Transaction> transactions,
            @JsonProperty("budgets") List<Budget> budgets
    ) {
    }

    @JsonIgnore
    public abstract boolean isExpensesExceededIncome();
}