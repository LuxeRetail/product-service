package com.luxeretail.category.domain;

import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.shared.domain.CatalogStatus;
import com.luxeretail.shared.domain.valueobject.EmployeeId;
import java.time.Instant;
import java.util.Objects;

public record Category(CategoryId categoryId, CategoryId parentCategoryId, String name,
                       String slug, CatalogStatus status, Instant createdAt, Instant updatedAt, EmployeeId createdByEmployeeId) {
    public static Category createDraft(CategoryId id, CategoryId parentId, String name, String slug,
                                       Instant now, EmployeeId employeeId) {
        Objects.requireNonNull(employeeId, "Creator employee ID");
        return new Category(id, parentId, name, slug, CatalogStatus.DRAFT, now, now, employeeId);
    }


    public Category revise(String name, String slug, Instant at) {
        requireEditable(at);
        return new Category(categoryId, parentCategoryId, name, slug, status, createdAt, at, createdByEmployeeId);
    }


    public Category moveUnder(CategoryId parentId, Instant at) {
        requireEditable(at);
        return new Category(categoryId, parentId, name, slug, status, createdAt, at, createdByEmployeeId);
    }


    public Category transitionTo(CatalogStatus next, Instant at) {
        status.requireTransitionTo(next);
        if (status == next) { return this; }
        requireEditable(at);
        return new Category(categoryId, parentCategoryId, name, slug, next, createdAt, at, createdByEmployeeId);
    }

    private void requireEditable(Instant at) {
        if (status == CatalogStatus.ARCHIVED) {
            throw new IllegalStateException("Archived category cannot be changed");
        }
        if (at.isBefore(updatedAt)) {
            throw new IllegalArgumentException("Update time cannot move backwards");
        }
    }

    public Category {
        Objects.requireNonNull(categoryId, "Category ID");
        Objects.requireNonNull(status, "Category status");
        Objects.requireNonNull(createdAt, "Category creation time");
        Objects.requireNonNull(updatedAt, "Category update time");
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Category update time cannot precede creation time");
        }
        if (name == null || name.isBlank() || slug == null || slug.isBlank()) {
            throw new IllegalArgumentException("Category name and slug are required");
        }
        if (categoryId.equals(parentCategoryId)) {
            throw new IllegalArgumentException("A category cannot be its own parent");
        }
    }
}
