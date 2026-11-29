package com.finance.services.category;

import com.finance.models.Category;
import com.finance.models.TransactionType;

import java.util.List;
import java.util.UUID;

public interface CategoryService {
    Category create(String name, TransactionType type, UUID userId);
    List<Category> getList(UUID userId);
    List<Category> getList(UUID userId, TransactionType type);
    void rename(UUID id, String name, UUID userId);
    void delete(UUID id, UUID userId);
}
