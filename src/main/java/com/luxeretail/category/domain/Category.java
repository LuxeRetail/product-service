package com.luxeretail.category.domain;

import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.shared.domain.CatalogStatus;
import java.util.Objects;

public record Category(CategoryId categoryId, CategoryId parentCategoryId, String name,
                       String slug, CatalogStatus status, Integer sortOrder) {
    public Category {
        Objects.requireNonNull(categoryId, "Category ID");
        Objects.requireNonNull(status, "Category status");
        if (name == null || name.isBlank() || slug == null || slug.isBlank()) {
            throw new IllegalArgumentException("Category name and slug are required");
        }
        if (categoryId.equals(parentCategoryId)) {
            throw new IllegalArgumentException("A category cannot be its own parent");
        }
    }
}
