package com.finance.models;

import java.util.UUID;

public record Category(UUID id, String name, TransactionType type) {
    public Category(String name, TransactionType type) {
        this(UUID.randomUUID(), name, type);
    }
}
