package com.luxeretail.product.domain;

import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.product.domain.valueobject.ProductId;
import com.luxeretail.product.domain.valueobject.Sku;
import com.luxeretail.shared.domain.CatalogStatus;
import java.time.Instant;
import com.luxeretail.shared.domain.valueobject.EmployeeId;
import java.util.Map;
import java.util.Objects;

public record Product(ProductId productId, CategoryId categoryId, String name, String slug, String description,
                      String brand, CatalogStatus status, Instant createdAt, Instant updatedAt,
                      Map<Sku, ProductVariant> variants, EmployeeId createdByEmployeeId) {

    public static Product createDraft(ProductId id, CategoryId categoryId, String name, String slug,
                                      String description, String brand, EmployeeId creator, Instant at) {
        Objects.requireNonNull(creator, "Creator employee ID");
        return new Product(id, categoryId, name, slug, description, brand, CatalogStatus.DRAFT, at, at, Map.of(), creator);
    }

    public Product {
        Objects.requireNonNull(productId, "Product ID");
        Objects.requireNonNull(categoryId, "Category ID");
        Objects.requireNonNull(status, "Product status");
        Objects.requireNonNull(createdAt, "Product creation time");
        Objects.requireNonNull(updatedAt, "Product update time");
        if (name == null || name.isBlank() || slug == null || slug.isBlank()) {
            throw new IllegalArgumentException("Product name and slug are required");
        }
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Product update time cannot precede creation time");
        }
        variants = Map.copyOf(variants);
        for (var entry : variants.entrySet()) {
            ProductVariant variant = entry.getValue();
            if (!entry.getKey().equals(variant.sku()) || !productId.equals(variant.productId())) {
                throw new IllegalArgumentException("Variant SKU and product ID must match the aggregate");
            }
        }
    }


    public Product revise(CategoryId categoryId, String name, String slug, String description, String brand, Instant at) {
        requireEditable(at);
        return new Product(productId, categoryId, name, slug, description, brand, status, createdAt, at, variants, createdByEmployeeId);
    }

    private void requireEditable(Instant at) {
        if (status == CatalogStatus.ARCHIVED) { throw new IllegalStateException("Archived product cannot be changed"); }
        if (at.isBefore(updatedAt)) { throw new IllegalArgumentException("Update time cannot move backwards"); }
    }

    public boolean isSellable(Sku sku) {
        var variant = variants.get(Objects.requireNonNull(sku, "SKU"));
        return status == CatalogStatus.ACTIVE && variant != null && variant.status() == CatalogStatus.ACTIVE;
    }
}
