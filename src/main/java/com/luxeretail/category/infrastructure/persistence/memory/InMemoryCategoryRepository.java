package com.luxeretail.category.infrastructure.persistence.memory;

import com.luxeretail.category.application.port.outbound.CategoryRepository;
import com.luxeretail.category.domain.Category;
import com.luxeretail.category.domain.valueobject.CategoryId;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class InMemoryCategoryRepository implements CategoryRepository {
    private final ConcurrentMap<CategoryId, Category> categories = new ConcurrentHashMap<>();

    @Override
    public boolean existsById(CategoryId id) {
        return categories.containsKey(id);
    }

    @Override
    public void add(Category category) {
        if (categories.putIfAbsent(category.categoryId(), category) != null) {
            throw new IllegalStateException("Category ID already exists");
        }
    }
}
